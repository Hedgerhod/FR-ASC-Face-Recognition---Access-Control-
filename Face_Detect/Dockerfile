# Sử dụng Python 3.7 base image
FROM python:3.7-slim as base

# Cài đặt system dependencies một lần và cache layer này
RUN apt-get update && apt-get install -y \
    libglib2.0-0 \
    libsm6 \
    libxext6 \
    libxrender-dev \
    libgomp1 \
    wget \
    && rm -rf /var/lib/apt/lists/* \
    && apt-get clean

# Stage 2: Dependencies
FROM base as dependencies

# Set working directory
WORKDIR /app

# Copy requirements.txt
COPY requirements.txt .

# Cấu hình pip với timeout và mirror
RUN pip install --no-cache-dir --upgrade pip

# Cài đặt PyTorch trước (package lớn nhất) với timeout
RUN pip install --no-cache-dir --timeout=300 \
    torch==1.13.1 torchvision==0.14.1 \
    --index-url https://download.pytorch.org/whl/cpu

# Cài đặt các package còn lại
RUN pip install --no-cache-dir --timeout=120 \
    easydict==1.9 \
    numpy==1.17.0 \
    opencv_python==4.2.0.34 \
    Pillow==7.1.2 \
    flask \
    flask-cors \
    requests

# Stage 3: Application
FROM dependencies as application

# Copy chỉ những file cần thiết (tránh copy toàn bộ thư mục)
COPY config.py .
COPY liveness_api.py .
COPY Silent-Face-Anti-Spoofing/ ./Silent-Face-Anti-Spoofing/

# Set environment variables
ENV PYTHONPATH=/app
ENV FLASK_APP=liveness_api.py
ENV PYTHONUNBUFFERED=1

# Expose port
EXPOSE 5000

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:5000/health || exit 1

# Command to run the application
CMD ["python", "liveness_api.py"]
