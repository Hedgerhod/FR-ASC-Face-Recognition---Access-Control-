# Cấu hình tối ưu hóa cho Liveness Detection API

# GPU Configuration
USE_GPU = True
GPU_ID = 0

# Image Processing
MAX_IMAGE_SIZE = 640  # Resize image nếu lớn hơn
MIN_FACE_SIZE = 2000  # Kích thước tối thiểu của khuôn mặt
MIN_CONFIDENCE = 0.2  # Confidence tối thiểu để trả về kết quả

# Model Configuration
MODEL_DIR = './Silent-Face-Anti-Spoofing/resources/anti_spoof_models'

# API Configuration
HOST = '0.0.0.0'
PORT = 5000
THREADED = True
DEBUG = False

# Performance Optimization
BATCH_SIZE = 4  # Cho batch processing (nếu cần)
ENABLE_CACHE = True  # Cache models

# Logging
LOG_LEVEL = 'INFO'
ENABLE_PERFORMANCE_LOGGING = True

# Tỷ lệ diện tích khuôn mặt/ảnh tối thiểu để xử lý (ví dụ: 0.2 = 20%)
FACE_AREA_RATIO_THRESHOLD = 0.1
