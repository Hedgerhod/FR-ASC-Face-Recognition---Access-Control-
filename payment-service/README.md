# 🏦 PayPal Payment Service

Hệ thống thanh toán PayPal microservice với đầy đủ tính năng cho việc tích hợp vào hệ thống e-commerce.

## 🌟 Tính năng chính

- ✅ **Tạo yêu cầu thanh toán PayPal** với hỗ trợ nhiều currency
- ✅ **Xử lý redirect và xác nhận** thanh toán từ PayPal  
- ✅ **Webhook PayPal** với xác thực chữ ký
- ✅ **Quản lý trạng thái thanh toán** (PENDING, COMPLETED, CANCELLED)
- ✅ **API kiểm tra trạng thái** theo orderId
- ✅ **API xác nhận nội bộ** cho các microservice khác
- ✅ **Idempotency support** ngăn duplicate payments
- ✅ **Comprehensive logging** cho monitoring
- ✅ **RESTful API design** chuẩn
- ✅ **CORS enabled** cho frontend integration
- ✅ **No security layer** - sẵn sàng cho microservice architecture

## 🚀 Quick Start

### 1. Khởi động service
```bash
# Windows
manage-service.bat

# Hoặc manually  
mvn spring-boot:run
```

### 2. Truy cập demo
- **System Overview**: http://localhost:8081/system-overview.html
- **Complete Flow Demo**: http://localhost:8081/complete-flow.html
- **API Testing**: http://localhost:8081/api-demo.html

## 📊 API Endpoints

### Main Payment APIs

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| `POST` | `/api/payments/create` | Tạo yêu cầu thanh toán PayPal |
| `GET` | `/api/payments/execute` | PayPal redirect xác nhận |
| `GET` | `/api/payments/cancel` | PayPal redirect hủy |
| `POST` | `/api/webhooks/paypal` | Webhook từ PayPal |
| `GET` | `/api/payments/{orderId}/status` | Kiểm tra trạng thái |
| `POST` | `/api/payments/confirm/internal` | Xác nhận nội bộ |

### Legacy/Additional APIs

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| `POST` | `/api/payments/prepare` | Chuẩn bị thông tin thanh toán |
| `POST` | `/api/payments/process` | Xử lý thanh toán |
| `POST` | `/api/payments/refund` | Hoàn tiền |
| `GET` | `/api/payments/health` | Health check |

## Cài đặt và Chạy

### 1. Yêu cầu hệ thống
- Java 17+
- Maven 3.6+
- PayPal Developer Account

### 2. Cấu hình PayPal
1. Đăng ký tài khoản PayPal Developer tại: https://developer.paypal.com/
2. Tạo ứng dụng mới và lấy Client ID và Client Secret
3. Cập nhật file `application.properties`:

```properties
# PayPal configuration
paypal.client.id=your-actual-client-id
paypal.client.secret=your-actual-client-secret
paypal.mode=sandbox  # Dùng 'live' cho production
```

### 3. Chạy ứng dụng
```bash
# Build project
mvn clean install

# Chạy ứng dụng
mvn spring-boot:run
```

Ứng dụng sẽ chạy trên: http://localhost:8081

### 4. Test ứng dụng
- Mở trình duyệt và truy cập: http://localhost:8081
- Điền thông tin thanh toán và nhấn "Create Payment"
- Sẽ được chuyển đến PayPal để hoàn tất thanh toán

## API Endpoints

### POST /api/payments/create
Tạo thanh toán mới

**Request Body:**
```json
{
  "amount": 10.00,
  "currency": "USD",
  "description": "Test Payment",
  "successUrl": "http://localhost:8081/api/payments/success",
  "cancelUrl": "http://localhost:8081/api/payments/cancel",
  "method": "paypal",
  "intent": "sale"
}
```

**Response:**
```json
{
  "paymentId": "PAY-1234567890",
  "status": "created",
  "approvalUrl": "https://www.sandbox.paypal.com/cgi-bin/webscr?cmd=_express-checkout&token=EC-1234567890",
  "success": true
}
```

### POST /api/payments/execute
Thực thi thanh toán sau khi người dùng xác nhận

**Parameters:**
- `paymentId`: ID của thanh toán
- `PayerID`: ID của người thanh toán (từ PayPal callback)

### GET /api/payments/{paymentId}
Lấy thông tin chi tiết thanh toán

### POST /api/payments/refund/{saleId}
Hoàn tiền

**Parameters:**
- `amount`: Số tiền hoàn (optional, hoàn toàn bộ nếu không chỉ định)
- `currency`: Loại tiền tệ (default: USD)

### GET /api/payments/success
Callback URL khi thanh toán thành công

### GET /api/payments/cancel
Callback URL khi thanh toán bị hủy

### GET /api/payments/health
Kiểm tra trạng thái service

## Cấu trúc Database (Tùy chọn)

Để lưu trữ lịch sử thanh toán, bạn có thể thêm:

```sql
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    payment_id VARCHAR(255) UNIQUE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(50) NOT NULL,
    description TEXT,
    payer_id VARCHAR(255),
    transaction_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## Troubleshooting

### Lỗi SSL/Certificate
Nếu gặp lỗi SSL trong môi trường development:
```properties
# Thêm vào application.properties
paypal.ssl.verification=false
```

### Lỗi CORS
Frontend và backend khác domain, đã được xử lý với `@CrossOrigin(origins = "*")` trong controller.

### Timeout Issues
Có thể điều chỉnh timeout trong PayPalConfig:
```properties
# Trong paypalSdkConfig()
configMap.put("http.connectionTimeout", "10000");
configMap.put("http.readTimeout", "60000");
```

## Bảo mật

**Quan trọng:** 
- Không bao giờ commit Client Secret vào source code
- Sử dụng environment variables hoặc external config cho production
- Luôn validate data từ client
- Sử dụng HTTPS trong production
- Implement proper authentication và authorization

## Dependencies chính

- Spring Boot 3.5.3
- PayPal REST API SDK 1.14.0
- Lombok
- Spring Web
- Spring Security

## Môi trường Development vs Production

### Development (Sandbox)
```properties
paypal.mode=sandbox
```

### Production
```properties
paypal.mode=live
paypal.client.id=${PAYPAL_CLIENT_ID}
paypal.client.secret=${PAYPAL_CLIENT_SECRET}
```
