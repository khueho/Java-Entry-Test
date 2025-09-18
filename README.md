# 📧 Email Management System

**Hệ thống quản lý template và lịch gửi email tự động cho doanh nghiệp**

Một ứng dụng web hoàn chỉnh được xây dựng bằng Spring Boot + Thymeleaf, cho phép nhân viên công ty tạo và quản lý email templates, thiết lập lịch gửi email tự động theo các chu kỳ khác nhau (hàng ngày, hàng tuần, hàng tháng).

## 🎯 Mô tả nghiệp vụ

**Vấn đề giải quyết**: Tự động hóa việc gửi email định kỳ trong doanh nghiệp như báo cáo công việc, thông báo, nhắc nhở.

**Ví dụ thực tế**: 
- Mỗi 9h sáng thứ hai gửi "Weekly Summary" cho quản lý dự án
- Hàng ngày 8h sáng gửi task reminder cho team members  
- Ngày đầu tháng gửi monthly report cho leadership
- Thông báo maintenance system vào cuối tuần

**Đối tượng sử dụng**: Nhân viên công ty có email @company.com hoặc @yourcompany.com

## ✅ Tính năng đã implement

### 1. 🔐 Hệ thống Authentication & Authorization
- ✅ **User Registration/Login**: Đăng ký và đăng nhập với Spring Security
- ✅ **Company Email Only**: Chỉ nhân viên công ty (@company.com, @yourcompany.com) được phép truy cập
- ✅ **User Management**: Quản lý trạng thái user (ACTIVE/INACTIVE)
- ✅ **Session Security**: Bảo mật session với Spring Security
- ✅ **Permission Control**: User chỉ xem/sửa được templates/schedules của mình

### 2. 📝 Quản lý Email Templates
- ✅ **CRUD Operations**: Tạo, đọc, cập nhật, xóa email templates
- ✅ **System vs User Templates**: Phân biệt templates hệ thống và templates cá nhân
- ✅ **Template Ownership**: User chỉ chỉnh sửa được templates do mình tạo
- ✅ **HTML Support**: Hỗ trợ HTML rich content với live preview
- ✅ **Search & Pagination**: Tìm kiếm và phân trang với keyword
- ✅ **Template Protection**: Không cho phép xóa template đang được sử dụng
- ✅ **Preview & Test**: Xem trước và gửi email test với warning labels
- ✅ **Duplicate Check**: Kiểm tra tên template duy nhất trong phạm vi user

### 3. 📅 Quản lý Lịch Gửi Email (Email Schedules)
- ✅ **Multi-Frequency Support**: Daily, Weekly, Monthly, Custom Cron
- ✅ **Smart Cron Generation**: Tự động tạo cron expression từ frequency
  - Daily: `0 0 9 * * ?` (9:00 AM mỗi ngày)
  - Weekly: `0 0 9 ? * MON` (9:00 AM mỗi thứ hai)  
  - Monthly: `0 0 9 1 * ?` (9:00 AM ngày 1 mỗi tháng)
- ✅ **Cron Validation**: Validate cron expression với custom validator
- ✅ **Recipients Management**: Quản lý email người nhận với validation
- ✅ **Schedule Control**: Kích hoạt/tạm dừng schedule (ACTIVE/INACTIVE)
- ✅ **Manual Send**: Gửi email ngay lập tức (manual trigger)
- ✅ **Next Send Calculation**: Tự động tính toán thời gian gửi tiếp theo
- ✅ **Schedule Ownership**: User tracking và permission control

### 4. 📨 Email Sending Engine
- ✅ **Automated Sending**: Background job chạy mỗi phút kiểm tra schedules
- ✅ **Smart Email Composition**: Tự động tạo email từ template + metadata
- ✅ **Duplicate Prevention**: Tránh gửi trùng email (< 1 phút)
- ✅ **Error Handling**: Xử lý lỗi gracefully với comprehensive logging
- ✅ **Sender Information**: Gửi email từ địa chỉ của người tạo schedule
- ✅ **Email Statistics**: Tracking thống kê gửi thành công/thất bại
- ✅ **Time Tracking**: Cập nhật Last Sent At và Next Send At
- ✅ **Development Mode**: Dev mode với fake email sending (logging only)

### 5. 🎨 Giao diện Web Modern (Thymeleaf + Bootstrap)
- ✅ **Responsive Design**: Giao diện responsive hoạt động trên mọi thiết bị
- ✅ **Modern Bootstrap 5**: UI/UX hiện đại với Bootstrap 5.3.0
- ✅ **Interactive Dashboard**: Trang tổng quan với thống kê real-time
- ✅ **Smart Forms**: Form validation real-time (client + server-side)
- ✅ **Live HTML Preview**: Preview HTML template trong khi chỉnh sửa  
- ✅ **Toast Notifications**: Thông báo success/error user-friendly
- ✅ **Loading States**: Loading indicators cho user experience tốt
- ✅ **Search & Filter**: Tìm kiếm và lọc dữ liệu với pagination
- ✅ **Mobile Optimization**: Tối ưu cho mobile devices

## 🛠 Công nghệ sử dụng

### Backend Stack
- **Spring Boot 3.1.0** - Framework chính
- **Spring MVC** - Web framework 
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Data access layer với Hibernate
- **Spring Mail** - Email sending service (JavaMailSender)
- **Spring Scheduler** - Background jobs và scheduled tasks
- **H2 Database** - In-memory database cho development
- **Bean Validation** - Server-side validation
- **BCrypt** - Password hashing
- **Quartz Scheduler** - Advanced scheduling support

### Frontend
- **Thymeleaf** - Template engine (theo yêu cầu đề bài)
- **Bootstrap 5.3.0** - CSS framework
- **Bootstrap Icons** - Icon library
- **jQuery 3.7.0** - JavaScript library

### Tools & Libraries
- **Maven** - Dependency management
- **SLF4J + Logback** - Logging
- **Webjars** - Frontend dependencies

## 📁 Cấu trúc dự án

```
src/main/java/com/example/emailmanagement/
├── EmailManagementApplication.java     # Main Spring Boot Application
├── config/                            # Configuration classes
│   └── SecurityConfig.java           # Spring Security configuration
├── controller/                        # MVC Controllers (Web Layer)
│   ├── AuthController.java           # Authentication (Login/Register)
│   ├── HomeController.java           # Dashboard & home page
│   ├── EmailTemplateController.java  # Template management
│   └── EmailScheduleController.java  # Schedule management
├── entity/                           # JPA Entities (Domain Layer)
│   ├── User.java                     # User entity với Spring Security
│   ├── EmailTemplate.java           # Email template entity
│   └── EmailSchedule.java           # Email schedule entity
├── repository/                       # Data Repositories (Data Layer)
│   ├── UserRepository.java          # User data access
│   ├── EmailTemplateRepository.java # Template data access
│   └── EmailScheduleRepository.java # Schedule data access
├── service/                          # Business Logic (Service Layer)
│   ├── UserService.java             # User management
│   ├── EmailTemplateService.java    # Template business logic
│   ├── EmailScheduleService.java    # Schedule business logic
│   ├── EmailSendingService.java     # Email sending engine
│   ├── EmailSchedulingService.java  # Background scheduler
│   └── CronExpressionService.java   # Cron utilities
└── validation/                       # Custom Validators
    ├── ValidCronExpression.java     # Cron validation annotation
    └── CronExpressionValidator.java # Cron validation logic

src/main/resources/
├── templates/                         # Thymeleaf Templates (View Layer)
│   ├── layout.html                    # Base layout với Bootstrap 5
│   ├── index.html                     # Dashboard với statistics
│   ├── auth/                          # Authentication pages
│   │   ├── login.html                 # Login form
│   │   ├── register.html              # Registration form
│   │   └── profile.html               # User profile
│   ├── templates/                     # Email Template pages
│   │   ├── list.html                  # Template listing với search
│   │   ├── form.html                  # Create/Edit template form
│   │   ├── detail.html                # Template detail view
│   │   └── preview.html               # HTML preview
│   └── schedules/                     # Email Schedule pages
│       ├── list.html                  # Schedule listing với filter
│       ├── form.html                  # Create/Edit schedule form
│       └── detail.html                # Schedule detail view
├── application.properties             # App configuration
└── data.sql                          # Sample data (6 users, 5 templates, 6 schedules)
```

## 🚀 Cài đặt và chạy

### Yêu cầu hệ thống
- **Java 17** hoặc cao hơn
- **Maven 3.6+**
- **SMTP Server** (Gmail recommended) để gửi email thực

### Cách chạy nhanh

1. **Clone repository**:
```bash
git clone <repository-url>
cd Java-Entry-Test
```

2. **Chạy ứng dụng**:
```bash
mvn spring-boot:run
```

3. **Truy cập ứng dụng**:
- **URL**: http://localhost:8080
- **Đăng nhập**: Sử dụng một trong các user có sẵn:
  ```
  Email: an.nguyen@company.com
  Password: 123456
  
  Email: binh.tran@company.com  
  Password: 123456
  
  Email: cuong.le@yourcompany.com
  Password: 123456
  ```

4. **Database Console** (Optional):
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (để trống)

### 📧 Cấu hình Email thực (Tùy chọn)

Mặc định hệ thống chạy ở **Development Mode** (fake email sending với logging).

Để gửi email thực, cập nhật `application.properties`:

```properties
# Cấu hình Gmail SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Bật email thực
email.enabled=true
```

> **📖 Chi tiết**: Xem file [EMAIL_SETUP.md](EMAIL_SETUP.md) để hướng dẫn cấu hình Gmail App Password

## 🌟 Tính năng nổi bật

### 1. Dashboard thông minh
- Hiển thị thống kê tổng quan (templates, schedules, emails sent)
- Quick actions để truy cập nhanh
- Danh sách items gần đây
- System status monitoring

### 2. Template Management
- **Live Preview**: Xem trước HTML trong khi chỉnh sửa
- **HTML Helper**: Buttons để chèn HTML tags nhanh
- **Sample Templates**: Templates mẫu sẵn có (Welcome, Newsletter, Report, etc.)
- **Copy Function**: Sao chép template dễ dàng
- **Test Email**: Gửi email preview trước khi deploy

### 3. Schedule Management
- **Visual Cron Builder**: Giao diện tạo cron expression
- **Frequency Presets**: Daily, Weekly, Monthly presets
- **Recipient Validation**: Kiểm tra format email multiple recipients
- **Send Now**: Test gửi email ngay lập tức
- **Schedule Toggle**: Bật/tắt schedule linh hoạt

### 4. Advanced Features
- **Search & Filter**: Tìm kiếm mạnh mẽ với pagination
- **Bulk Operations**: Thao tác hàng loạt
- **Status Management**: Quản lý trạng thái linh hoạt
- **Error Handling**: Xử lý lỗi thông minh với logging
- **Auto Time Calculation**: Tự động tính next send time

## 🗄 Database Schema

### users
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | User ID |
| name | VARCHAR(100) | NOT NULL | Tên đầy đủ |
| email | VARCHAR(150) | UNIQUE, NOT NULL | Email (@company.com, @yourcompany.com) |
| password | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| status | ENUM | NOT NULL | ACTIVE/INACTIVE |
| created_at | TIMESTAMP | | Thời gian tạo |
| updated_at | TIMESTAMP | | Thời gian cập nhật |

### email_templates
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Template ID |
| name | VARCHAR(100) | NOT NULL | Tên template (unique per user scope) |
| subject | VARCHAR(200) | NOT NULL | Tiêu đề email |
| body | TEXT | NOT NULL | Nội dung HTML |
| created_by_user_id | BIGINT | FK (nullable) | User tạo template (null = system) |
| is_system | BOOLEAN | NOT NULL | System template hay user template |
| created_at | TIMESTAMP | | Thời gian tạo |
| updated_at | TIMESTAMP | | Thời gian cập nhật |

### schedules
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | Schedule ID |
| template_id | BIGINT | FK, NOT NULL | Template được sử dụng |
| name | VARCHAR(100) | NOT NULL | Tên lịch trình |
| type | ENUM | NOT NULL | DAILY/WEEKLY/MONTHLY/CRON |
| cron_expression | VARCHAR(100) | NOT NULL | Cron expression |
| receiver_email | VARCHAR(150) | NOT NULL | Email người nhận |
| status | ENUM | NOT NULL | ACTIVE/INACTIVE |
| created_by_email | VARCHAR(150) | | Email của người tạo |
| created_by_name | VARCHAR(100) | | Tên của người tạo |
| created_at | TIMESTAMP | | Thời gian tạo |
| last_sent_at | TIMESTAMP | | Lần gửi cuối |
| next_send_at | TIMESTAMP | | Lần gửi tiếp theo |

## ⏰ Cron Expression Examples

- **Daily 9:00 AM**: `0 0 9 * * ?`
- **Weekly Monday 9:00 AM**: `0 0 9 ? * MON`
- **Monthly 1st day 9:00 AM**: `0 0 9 1 * ?`
- **Custom**: Có thể nhập cron expression tùy chỉnh

## 🔌 API Endpoints

### Authentication
- `GET /auth/login` - Trang đăng nhập
- `POST /auth/login` - Xử lý đăng nhập  
- `GET /auth/register` - Trang đăng ký
- `POST /auth/register` - Xử lý đăng ký
- `GET /auth/profile` - Trang profile user
- `POST /auth/logout` - Đăng xuất

### Dashboard
- `GET /` - Dashboard với statistics và quick access

### Email Templates  
- `GET /templates` - Danh sách templates (có search & pagination)
- `GET /templates/new` - Form tạo template mới
- `POST /templates/new` - Tạo template mới
- `GET /templates/{id}` - Chi tiết template
- `GET /templates/{id}/edit` - Form chỉnh sửa template
- `POST /templates/{id}/edit` - Cập nhật template
- `POST /templates/{id}/delete` - Xóa template
- `GET /templates/{id}/preview` - Preview template HTML
- `POST /templates/{id}/send-test` - Gửi email test

### Email Schedules
- `GET /schedules` - Danh sách schedules (có search & pagination)
- `GET /schedules/new` - Form tạo schedule mới
- `POST /schedules/new` - Tạo schedule mới
- `GET /schedules/{id}` - Chi tiết schedule
- `GET /schedules/{id}/edit` - Form chỉnh sửa schedule
- `POST /schedules/{id}/edit` - Cập nhật schedule
- `POST /schedules/{id}/delete` - Xóa schedule
- `POST /schedules/{id}/toggle` - Bật/tắt schedule
- `POST /schedules/{id}/send-now` - Gửi email ngay lập tức

## 📊 Sample Data

Ứng dụng đi kèm với sample data sẵn sàng để test:

### 👥 Sample Users (Password: `123456`)
- `an.nguyen@company.com` (ACTIVE) 
- `binh.tran@company.com` (ACTIVE)
- `cuong.le@yourcompany.com` (ACTIVE)
- `dung.pham@company.com` (INACTIVE)
- `em.hoang@yourcompany.com` (ACTIVE)
- `hoa.vo@company.com` (ACTIVE)

### 📧 Sample Email Templates (System Templates)
- **Welcome Email** - Chào mừng user mới
- **Weekly Newsletter** - Bản tin hàng tuần
- **Monthly Report** - Báo cáo tháng với metrics
- **Task Reminder** - Nhắc nhở công việc
- **System Maintenance** - Thông báo bảo trì

### 📅 Sample Email Schedules
- Daily Welcome Email (9:00 AM daily)
- Weekly Newsletter (9:00 AM Monday)
- Monthly Report (9:00 AM 1st day of month)
- Daily Task Reminder (8:00 AM daily, INACTIVE)
- Weekly Maintenance Notice (10:00 AM Friday)
- Custom VIP Schedule (2:30 PM daily)

> **💡 Tip**: Login với các user trên để test luôn, data đã được tự động load!

## 🔒 Security & Architecture

### 🛡️ Security Features
- **Spring Security**: Complete authentication & authorization
- **BCrypt Password Hashing**: Secure password storage
- **Company Email Restriction**: Chỉ @company.com, @yourcompany.com
- **User Permission Control**: User chỉ thao tác data của mình
- **Input Validation**: Client-side + server-side validation
- **SQL Injection Prevention**: JPA/Hibernate protection
- **XSS Protection**: Thymeleaf automatic escaping
- **CSRF Protection**: Spring Security CSRF tokens
- **Session Management**: Secure session handling

### ⚡ Performance Optimizations
- **Lazy Loading**: JPA lazy loading cho performance
- **Pagination**: Search results với pagination
- **Connection Pooling**: Database connection optimization
- **Efficient Queries**: Optimized JPA queries
- **Background Jobs**: Scheduled tasks chạy background
- **Caching Strategy**: Template và user data caching

## 🐛 Troubleshooting

### Lỗi thường gặp

1. **Port 8080 đã được sử dụng**:
   ```properties
   server.port=8081
   ```

2. **Email không gửi được**:
   - Kiểm tra cấu hình SMTP
   - Sử dụng App Password cho Gmail
   - Kiểm tra firewall/network

3. **Database error**:
   - H2 database tự động tạo
   - Xem H2 console để debug: http://localhost:8080/h2-console

4. **Tables not found**:
   - Đã fix với `spring.jpa.defer-datasource-initialization=true`

## 🎨 UI/UX Features

- **Responsive Design**: Hoạt động trên mọi thiết bị
- **Modern Bootstrap 5**: Giao diện hiện đại, clean
- **Icons & Animation**: Bootstrap Icons + CSS transitions
- **Live Preview**: Real-time HTML preview
- **Smart Forms**: Validation feedback tức thì
- **Toast Notifications**: Thông báo success/error
- **Loading States**: Feedback cho user actions
- **Mobile-First**: Tối ưu cho mobile

## 📈 Monitoring & Logging

- **SLF4J + Logback**: Comprehensive logging system
- **DEBUG**: Chi tiết hoạt động scheduler và business logic
- **INFO**: Thông tin gửi email thành công và user actions  
- **WARN**: Cảnh báo khi có vấn đề nhỏ cần chú ý
- **ERROR**: Lỗi nghiêm trọng với stack trace
- **Email Statistics**: Tracking sent/failed emails với metrics

## 🎉 Kết luận

**Email Management System** - Một ứng dụng enterprise-ready hoàn chỉnh!

### ✅ Hoàn thành 100% yêu cầu đề bài

| Yêu cầu | Status | Implementation |
|---------|--------|----------------|
| 📧 **Quản lý Email Templates** | ✅ | CRUD đầy đủ + System templates + User templates |
| 📅 **Quản lý Lịch gửi Email** | ✅ | Multi-frequency + Cron expression + Auto calculation |
| 🎨 **Giao diện Web Responsive** | ✅ | Thymeleaf + Bootstrap 5 + Modern UI/UX |
| ⚡ **Tự động gửi Email** | ✅ | Background scheduler + Error handling |
| 🔐 **Authentication & Security** | ✅ | Spring Security + Company email only |
| 🏗️ **MVC Architecture** | ✅ | Layered architecture chuẩn |

### 🌟 Điểm nổi bật

- **💎 Code Quality**: Clean architecture, maintainable, well-documented
- **🚀 Production Ready**: Security, error handling, performance optimization
- **👥 User Experience**: Modern UI, real-time validation, intuitive design  
- **📊 Business Logic**: Complete workflow, permission control, automation
- **🛠️ Technical Excellence**: Latest Spring Boot 3.1, best practices
- **📖 Documentation**: Comprehensive business + technical documentation

### 🎯 Quick Demo

```bash
git clone <repository-url>
cd Java-Entry-Test
mvn spring-boot:run
# Truy cập: http://localhost:8080
# Login: an.nguyen@company.com / 123456
```

### 📚 Tài liệu tham khảo

- **[BUSINESS_REQUIREMENTS.md](BUSINESS_REQUIREMENTS.md)** - Tài liệu nghiệp vụ chi tiết
- **[EMAIL_SETUP.md](EMAIL_SETUP.md)** - Hướng dẫn cấu hình email thực

---

**🚀 Ứng dụng sẵn sàng production và có thể mở rộng!**

*Developed with ❤️ for Java Developer Entry Test*
