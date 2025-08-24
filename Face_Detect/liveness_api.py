from flask import Flask, request, jsonify
from flask_cors import CORS
import cv2
import numpy as np
import base64
import sys
import os
import time
from config import *
import torch
import torch.nn.functional as F

sys.path.append('./Silent-Face-Anti-Spoofing')
from src.anti_spoof_predict import AntiSpoofPredict
from src.generate_patches import CropImage
from src.utility import parse_model_name

app = Flask(__name__)
CORS(app)

model_dir = MODEL_DIR
image_cropper = CropImage()

# Tối ưu: Load model một lần khi khởi tạo
class OptimizedAntiSpoofPredict:
    def __init__(self, device_id=GPU_ID):
        if USE_GPU and torch.cuda.is_available():
            self.device = torch.device("cuda:{}".format(device_id))
        else:
            self.device = torch.device("cpu")
        self.models = {}
        self.model_test = AntiSpoofPredict(device_id)
        self._load_all_models()
        print(f"Models loaded on device: {self.device}")

    def _load_all_models(self):
        """Load tất cả model một lần và cache"""
        for model_name in os.listdir(model_dir):
            model_path = os.path.join(model_dir, model_name)
            h_input, w_input, model_type, scale = parse_model_name(model_name)

            # Load model và cache
            self.model_test._load_model(model_path)
            self.models[model_name] = {
                'model': self.model_test.model,
                'h_input': h_input,
                'w_input': w_input,
                'model_type': model_type,
                'scale': scale
            }

    def predict_batch(self, imgs, model_name):
        """Predict batch để tối ưu GPU"""
        model_info = self.models[model_name]
        model = model_info['model']

        from src.data_io import transform as trans
        test_transform = trans.Compose([
            trans.ToTensor(),
        ])

        # Batch processing
        batch_tensors = []
        for img in imgs:
            img_tensor = test_transform(img)
            batch_tensors.append(img_tensor)

        batch = torch.stack(batch_tensors).to(self.device)

        model.eval()
        with torch.no_grad():
            result = model.forward(batch)
            result = F.softmax(result, dim=1).cpu().numpy()
        return result

    def predict(self, img, model_name):
        """Predict sử dụng model đã cache"""
        model_info = self.models[model_name]
        model = model_info['model']

        from src.data_io import transform as trans
        test_transform = trans.Compose([
            trans.ToTensor(),
        ])
        img = test_transform(img)
        img = img.unsqueeze(0).to(self.device)

        model.eval()
        with torch.no_grad():
            result = model.forward(img)
            result = F.softmax(result).cpu().numpy()
        return result

    def get_bbox(self, frame):
        """Sử dụng detector từ model_test"""
        return self.model_test.get_bbox(frame)

# Khởi tạo model tối ưu
optimized_predictor = OptimizedAntiSpoofPredict(GPU_ID)

@app.route('/liveness', methods=['POST'])
def liveness():
    start_time = time.time()
    if 'faceImageFile' not in request.files:
        return jsonify({'success': False, 'message': 'No image file provided'}), 400

    file = request.files['faceImageFile']
    if file.filename == '':
        return jsonify({'success': False, 'message': 'Empty file name'}), 400

    try:
        # Đọc file ảnh trực tiếp
        file_bytes = file.read()
        np_arr = np.frombuffer(file_bytes, np.uint8)
        frame = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)
    except Exception as e:
        return jsonify({'success': False, 'message': f'Invalid image file: {e}'}), 400

    # Lấy tất cả bbox khuôn mặt
    try:
        bboxes = optimized_predictor.model_test.get_bboxes(frame)
    except Exception as e:
        return jsonify({'success': False, 'message': f'Face detection error: {e}'}), 400

    # Nếu không có khuôn mặt nào
    if not bboxes:
        print('No face detected.')
        return jsonify({'success': True, 'faces': [], 'message': 'No face detected.'})

    # Chỉ nhận và xử lý khuôn mặt lớn nhất (gần nhất)
    largest_bbox = max(bboxes, key=lambda b: b[2]*b[3])
    face_area = largest_bbox[2] * largest_bbox[3]
    img_area = frame.shape[0] * frame.shape[1]
    face_ratio = face_area / img_area
    print(f'Face bbox: {largest_bbox}, Face area: {face_area}, Img area: {img_area}, Face ratio: {face_ratio:.3f}, Threshold: {FACE_AREA_RATIO_THRESHOLD}')
    if face_ratio < FACE_AREA_RATIO_THRESHOLD:
        print('Face too small, skip liveness check.')
        return jsonify({'success': True, 'faces': [], 'message': 'Face too small, Please come closer.'})

    # Chỉ xử lý khuôn mặt lớn nhất này
    image_bbox = largest_bbox
    results = []
    prediction = np.zeros((1, 3))

    # Tối ưu: Batch processing cho tất cả models
    cropped_images = []
    model_names = []

    for model_name in optimized_predictor.models.keys():
        model_info = optimized_predictor.models[model_name]
        h_input, w_input, scale = model_info['h_input'], model_info['w_input'], model_info['scale']

        param = {
            "org_img": frame,
            "bbox": image_bbox,
            "scale": scale,
            "out_w": w_input,
            "out_h": h_input,
            "crop": True,
        }
        if scale is None:
            param["crop"] = False
        img = image_cropper.crop(**param)
        cropped_images.append(img)
        model_names.append(model_name)

    # Tối ưu: Predict từng model một cách tuần tự (vì mỗi model có thể có kích thước khác nhau)
    for i, model_name in enumerate(model_names):
        prediction += optimized_predictor.predict(cropped_images[i], model_name)

    label = int(np.argmax(prediction))
    value = float(prediction[0][label] / 2)
    label_str = 'real' if label == 1 else 'fake'

    # Nếu confidence quá thấp thì không trả về khuôn mặt
    if value < MIN_CONFIDENCE:
        return jsonify({'success': True, 'faces': [], 'message': 'Face detected but confidence too low.'})

    # Crop khuôn mặt từ bounding box và điều chỉnh thành hình vuông
    x1, y1, width, height = int(image_bbox[0]), int(image_bbox[1]), int(image_bbox[2]), int(image_bbox[3])
    size = max(width, height)  # Lấy kích thước lớn nhất để tạo hình vuông

    # Tính toán lại tọa độ để giữ hình vuông
    x1 = max(0, x1 - (size - width) // 2)
    y1 = max(0, y1 - (size - height) // 2)
    x2 = x1 + size
    y2 = y1 + size

    # Đảm bảo tọa độ không vượt quá kích thước ảnh
    x2 = min(frame.shape[1], x2)
    y2 = min(frame.shape[0], y2)

    cropped_face = frame[y1:y2, x1:x2]

    # Resize ảnh đã crop về 300x300
    resized_face = cv2.resize(cropped_face, (300, 300), interpolation=cv2.INTER_AREA)

    # Chuyển đổi ảnh sang grayscale (đen trắng)
    grayscale_face = cv2.cvtColor(resized_face, cv2.COLOR_BGR2GRAY)

    # Chuyển đổi ảnh đã xử lý sang base64 mà không giảm chất lượng
    encode_param = [int(cv2.IMWRITE_JPEG_QUALITY), 100]
    # _, buffer = cv2.imencode('.jpg', grayscale_face, encode_param)
    # face_base64 = base64.b64encode(buffer).decode('utf-8')
    _, buffer = cv2.imencode('.jpg', resized_face, encode_param)
    face_base64 = base64.b64encode(buffer).decode('utf-8')
    results.append({
        'bbox': [
            int(image_bbox[0]),
            int(image_bbox[1]),
            int(image_bbox[0] + image_bbox[2]),
            int(image_bbox[1] + image_bbox[3])
        ],
        'liveness': label_str,
        'confidence': value,
        'processed_face': face_base64
    })

    processing_time = time.time() - start_time

    response = {
        'success': True,
        'faces': results,
        'processing_time_ms': round(processing_time * 1000, 2),
        'message': 'Face detected and liveness checked.'
    }

    if ENABLE_PERFORMANCE_LOGGING:
        print(f"Processing time: {processing_time*1000:.2f}ms")

    return jsonify(response)

@app.route('/config', methods=['GET'])
def get_config():
    return jsonify({
        'FACE_AREA_RATIO_THRESHOLD': FACE_AREA_RATIO_THRESHOLD
    })


if __name__ == '__main__':
    print("Starting optimized liveness detection API...")
    print(f"GPU available: {torch.cuda.is_available()}")
    if torch.cuda.is_available():
        print(f"GPU device: {torch.cuda.get_device_name(0)}")
    print(f"Configuration: MAX_IMAGE_SIZE={MAX_IMAGE_SIZE}, MIN_FACE_SIZE={MIN_FACE_SIZE}")
    app.run(host=HOST, port=PORT, threaded=THREADED, debug=DEBUG)