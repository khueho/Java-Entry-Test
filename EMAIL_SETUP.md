# 📧 Hướng dẫn cấu hình gửi email thực

## 🚀 Cách 1: Sử dụng Gmail (Khuyến nghị)

### Bước 1: Tạo App Password cho Gmail
1. Đăng nhập vào Gmail của bạn
2. Truy cập **Google Account Settings** → **Security**
3. Bật **2-Step Verification** (nếu chưa bật)
4. Tìm **App passwords** và tạo mật khẩu ứng dụng mới
5. Chọn **Mail** và **Other**, đặt tên là "Email Management System"
6. Copy mật khẩu 16 ký tự được tạo

### Bước 2: Cập nhật application.properties
Thay đổi trong file `src/main/resources/application.properties`:

```properties
spring.mail.username=your-email@gmail.com         # Thay bằng email Gmail của bạn
spring.mail.password=abcd efgh ijkl mnop          # Thay bằng App Password (16 ký tự)
```

## 🔧 Cách 2: Sử dụng Outlook/Hotmail

Thay đổi cấu hình:
```properties
spring.mail.host=smtp-mail.outlook.com
spring.mail.port=587
spring.mail.username=your-email@outlook.com
spring.mail.password=your-password
```

## 📮 Cách 3: Sử dụng SMTP khác

### Yahoo Mail:
```properties
spring.mail.host=smtp.mail.yahoo.com
spring.mail.port=587
spring.mail.username=your-email@yahoo.com
spring.mail.password=your-app-password
```

### Custom SMTP Server:
```properties
spring.mail.host=mail.your-company.com
spring.mail.port=587
spring.mail.username=your-email@your-company.com
spring.mail.password=your-password
```

## ⚡ Test nhanh

1. Cập nhật thông tin email trong `application.properties`
2. Khởi động lại ứng dụng: `mvn spring-boot:run`
3. Đăng nhập vào hệ thống
4. Vào **Email Templates** → chọn template → **Send Test Email**

## 🔐 Bảo mật

**⚠️ LƯU Ý:** Không commit mật khẩu email vào Git!

### Cách bảo mật tốt hơn:
Tạo file `application-local.properties` (đã được ignore trong .gitignore):

```properties
spring.mail.username=your-real-email@gmail.com
spring.mail.password=your-real-app-password
```

Chạy ứng dụng với profile:
```bash
mvn spring-boot:run -Dspring.profiles.active=local
```

## 🛠️ Troubleshooting

### Lỗi thường gặp:

1. **Authentication failed**
   - Kiểm tra App Password Gmail
   - Đảm bảo 2FA đã bật

2. **Connection timeout**
   - Kiểm tra firewall/proxy
   - Thử port 465 (SSL) thay vì 587

3. **Invalid credentials**
   - Kiểm tra email và password
   - Với Gmail: phải dùng App Password, không phải password thường

### Cấu hình cho Gmail với SSL (port 465):
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=465
spring.mail.properties.mail.smtp.ssl.enable=true
```

## 📝 Test email hoạt động

Sau khi cấu hình, bạn có thể test bằng cách:

1. Vào trang **Email Templates**
2. Chọn bất kỳ template nào
3. Click **Send Test Email**
4. Nhập email nhận và gửi thử

Nếu thành công, bạn sẽ thấy thông báo "Email đã gửi thành công" và email sẽ xuất hiện trong hộp thư người nhận.
