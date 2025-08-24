# Hướng dẫn chạy Face_Detect

## 1. Yêu cầu hệ thống
- **Python 3.7** trở lên
- **Windows** (khuyến nghị)

## 2. Các bước thực hiện

### Bước 1: Giải nén/copy toàn bộ folder
- Đảm bảo bạn nhận được đầy đủ các file và thư mục, bao gồm cả `Silent-Face-Anti-Spoofing`, `liveness_api.py`, `config.py`, `requirements.txt`, ...

### Bước 2: Tạo và kích hoạt môi trường ảo mới
- Mở **Command Prompt** hoặc **PowerShell** tại thư mục `Face_Detect`.
- Tạo môi trường ảo mới:

```sh
python -m venv venv
```

- Kích hoạt môi trường ảo:
  - **Windows:**
    ```sh
    venv\Scripts\activate
    ```
  - **Mac/Linux:**
    ```sh
    source venv/bin/activate
    ```

### Bước 3: Cài đặt các thư viện cần thiết

```sh
pip install -r requirements.txt
```

### Bước 4: Chạy API

```sh
python liveness_api.py
```

- API sẽ chạy trên địa chỉ: `http://0.0.0.0:5000` hoặc `http://localhost:5000`

### Bước 5: Gửi yêu cầu tới API
- Có thể dùng **Postman**, **curl** hoặc giao diện web (nếu có) để gửi ảnh kiểm tra liveness.

---

## Lưu ý
- Đảm bảo các file model (`.pth`, `.caffemodel`, `.prototxt`) vẫn nằm đúng vị trí như ban đầu.
- Nếu gặp lỗi về thư viện, kiểm tra lại phiên bản Python và nội dung `requirements.txt`.

---

## Tóm tắt nhanh
1. `python -m venv venv`
2. `venv\Scripts\activate` (Windows) hoặc `source venv/bin/activate` (Mac/Linux)
3. `pip install -r requirements.txt`
4. `python liveness_api.py` 