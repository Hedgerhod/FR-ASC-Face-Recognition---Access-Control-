# FRACS - Face Recognition Access Control System

Hệ thống kiểm soát ra vào sử dụng công nghệ nhận diện khuôn mặt và quản lý gói cước cho SEP490_G25.

## 📋 Tổng quan

FRACS là một hệ thống toàn diện cho việc quản lý kiểm soát ra vào sử dụng công nghệ nhận diện khuôn mặt, được xây dựng với kiến trúc microservices sử dung Spring Boot và React.

### 🏗️ Kiến trúc hệ thống

Dự án được thiết kế theo kiến trúc microservices bao gồm:

#### Backend Services (Spring Boot)
- **API Gateway** (Port 8085) - Cổng giao tiếp chính
- **Eureka Server Cluster** (Ports 8761-8763) - Service Discovery
- **User Service** (Port 8081) - Quản lý người dùng
- **Access Control Service** (Port 8083) - Kiểm soát ra vào  
- **Access Management Service** (Port 8082) - Quản lý quyền truy cập
- **Control Point Service** (Port 8080) - Quản lý điểm kiểm soát
- **Package Service** (Port 8086) - Quản lý gói cước
- **Payment Service** (Port 8088) - Xử lý thanh toán
- **Notification Service** (Port 8084) - Dịch vụ thông báo

#### Frontend
- **React Application** (Port 8040) - Giao diện người dùng

#### AI Services
- **Face Detection API** (Port 5000) - Phát hiện và xác thực khuôn mặt

## 🛠️ Công nghệ sử dụng

### Backend
- **Java 17** với **Spring Boot 3.5.0**
- **Spring Cloud 2025.0.0** cho microservices
- **Netflix Eureka** cho service discovery
- **Spring Cloud Gateway** cho API Gateway
- **JWT** cho authentication
- **Microsoft SQL Server** cho database
- **Redis** cho caching
- **RabbitMQ** cho message queue
- **AWS Services** (S3, Rekognition)
- **Docker & Docker Compose** cho containerization

### Frontend
- **React 19.1.0** với **TypeScript**
- **Vite** cho build tool
- **TailwindCSS** cho styling
- **Redux Toolkit** cho state management
- **Socket.IO** cho real-time communication

### AI/ML
- **Python 3.7+** 
- **Silent Face Anti-Spoofing** cho liveness detection
- **OpenCV** cho computer vision

## 🚀 Hướng dẫn cài đặt

### Yêu cầu hệ thống
- **Docker** & **Docker Compose**
- **Java 17+** (nếu chạy local)
- **Node.js 18+** (nếu chạy frontend local)
- **Python 3.7+** (cho Face Detection API)

### 1. Clone repository
```bash
git clone <repository-url>
cd SEP490_G25_FR-ACS
```

### 2. Cấu hình Environment Variables
Tạo file `.env` trong thư mục `dockerfiles/` với các biến sau:
```env
# Database Configuration
DB_URL=jdbc:sqlserver://localhost:1433;databaseName=fracs_db;trustServerCertificate=true
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=your_jwt_secret_key
JWT_EXPIRATION_MS=86400000
JWT_REFRESH_EXPIRATION_MS=604800000

# Email Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_password

# AWS Configuration
AWS_ACCESS_KEY=your_aws_access_key
AWS_SECRET_KEY=your_aws_secret_key
AWS_REGION=us-west-2
AWS_REKOGNITION_COLLECTION_ID=your_collection_id
AWS_S3_BUCKET=your_s3_bucket
AWS_S3_PRESIGNED_URL_DURATION_SECONDS=3600

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# RabbitMQ Configuration
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VIRTUAL_HOST=/

# Security Configuration
SECURITY_AES_SECRET_KEY=your_aes_secret_key

# Google OAuth
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
```

### 3. Chạy với Docker Compose
```bash
# Di chuyển đến thư mục dockerfiles
cd dockerfiles

# Chạy toàn bộ hệ thống
docker-compose up -d

# Hoặc chỉ chạy backend services
docker-compose up -d eureka-server-1 eureka-server-2 eureka-server-3 api-gateway user-service access-control-service access-management-service
```

### 4. Cài đặt Face Detection API
```bash
# Di chuyển đến thư mục Face_Detect
cd Face_Detect

# Tạo môi trường ảo
python -m venv venv

# Kích hoạt môi trường ảo
# Windows:
venv\Scripts\activate
# Mac/Linux:
source venv/bin/activate

# Cài đặt dependencies
pip install -r requirements.txt

# Chạy API
python liveness_api.py
```

### 5. Chạy Frontend (Development)
```bash
# Di chuyển đến thư mục Project_DA
cd Project_DA

# Cài đặt dependencies
npm install

# Chạy development server
npm run dev
```

## 📊 Monitoring & Logging

Hệ thống tích hợp các công cụ monitoring:

### ELK Stack
```bash
cd elk-stack
docker-compose up -d
```

### Prometheus & Grafana
```bash
cd monitoring
docker-compose up -d
```

### Zipkin Tracing
```bash
docker-compose -f docker-compose-zipkin.yml up -d
```

## 🔗 Endpoints chính

- **Frontend**: http://localhost:8040
- **API Gateway**: http://localhost:8085
- **Swagger Documentation**: http://localhost:8085/swagger-ui.html
- **Eureka Dashboard**: http://localhost:8761
- **Face Detection API**: http://localhost:5000
- **Grafana**: http://localhost:3000
- **Prometheus**: http://localhost:9090

## 🧪 Testing

```bash
# Chạy tests cho tất cả services
./mvnw test

# Chạy test cho service cụ thể
cd user-service
./mvnw test
```

## 📝 API Documentation

API documentation được tự động generate bằng OpenAPI 3.0 và có thể truy cập tại:
- Swagger UI: http://localhost:8085/swagger-ui.html
- OpenAPI Spec: http://localhost:8085/v3/api-docs

## 🤝 Contributing

1. Fork repository
2. Tạo feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Tạo Pull Request

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

## 👥 Team

**SEP490_G25** - Face Recognition Access Control System

---
