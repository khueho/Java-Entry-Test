# 📋 TÀI LIỆU NGHIỆP VỤ - HỆ THỐNG QUẢN LÝ EMAIL

## 🎯 TỔNG QUAN NGHIỆP VỤ

### 1. Mục đích của hệ thống
Hệ thống **Email Management System** được xây dựng nhằm tự động hóa quy trình gửi email định kỳ trong doanh nghiệp. Hệ thống cho phép tạo và quản lý các mẫu email (templates) và thiết lập lịch gửi email tự động theo các chu kỳ khác nhau.

### 2. Phạm vi áp dụng
- **Đối tượng sử dụng**: Nhân viên công ty có email công ty (@company.com, @yourcompany.com)
- **Phạm vi**: Gửi email nội bộ và ra bên ngoài theo lịch định sẵn
- **Mục tiêu**: Tự động hóa việc gửi báo cáo định kỳ, thông báo, nhắc nhở

---

## 🏢 CÁC ACTOR (ĐỐI TƯỢNG THAM GIA)

### 1. **Nhân viên công ty (Employee)**
- **Quyền hạn**: Tạo, chỉnh sửa, xóa templates và schedules của mình
- **Điều kiện**: Phải có email công ty (@company.com hoặc @yourcompany.com)
- **Chức năng**: 
  - Quản lý email templates cá nhân
  - Tạo và quản lý lịch gửi email
  - Gửi email test và preview

### 2. **Hệ thống (System)**
- **Chức năng**: Tự động gửi email theo lịch đã định
- **Hoạt động**: Chạy background job mỗi phút để kiểm tra và gửi email
- **Quản lý**: System templates (mẫu email có sẵn cho tất cả user)

---

## 📝 CÁC THỰC THỂ NGHIỆP VỤ CHÍNH

### 1. **User (Người dùng)**
```
- ID: Định danh duy nhất
- Name: Tên đầy đủ của người dùng
- Email: Email công ty (username cho đăng nhập)
- Password: Mật khẩu đã mã hóa
- Status: ACTIVE/INACTIVE
- Created At/Updated At: Thời gian tạo/cập nhật
```

**Quy tắc nghiệp vụ**:
- Email phải thuộc domain công ty (@company.com, @yourcompany.com)
- Chỉ user ACTIVE mới được phép đăng nhập và gửi email
- Email phải duy nhất trong hệ thống

### 2. **Email Template (Mẫu email)**
```
- ID: Định danh duy nhất
- Name: Tên template (duy nhất trong phạm vi user)
- Subject: Tiêu đề email
- Body: Nội dung email (hỗ trợ HTML)
- Created By: Người tạo template (null cho system templates)
- Is System: Template hệ thống hay user template
- Created At/Updated At: Thời gian tạo/cập nhật
```

**Phân loại**:
- **System Templates**: Do hệ thống tạo sẵn, tất cả user đều xem được nhưng không chỉnh sửa được
- **User Templates**: Do user tạo, chỉ user đó mới xem và chỉnh sửa được

**Quy tắc nghiệp vụ**:
- Tên template phải duy nhất trong phạm vi templates mà user có thể truy cập
- Không được xóa template đang được sử dụng trong schedule
- Nội dung hỗ trợ HTML với live preview

### 3. **Email Schedule (Lịch gửi email)**
```
- ID: Định danh duy nhất
- Template: Template được sử dụng
- Name: Tên lịch trình
- Type: Loại lịch (DAILY/WEEKLY/MONTHLY/CRON)
- Cron Expression: Biểu thức cron để xác định thời gian gửi
- Receiver Email: Email người nhận
- Status: ACTIVE/INACTIVE
- Created By Email/Name: Thông tin người tạo
- Created At: Thời gian tạo
- Last Sent At: Lần gửi cuối cùng
- Next Send At: Lần gửi tiếp theo
```

**Quy tắc nghiệp vụ**:
- Chỉ schedule ACTIVE mới được gửi email tự động
- Cron expression phải hợp lệ
- Email người nhận phải đúng định dạng
- Hệ thống tự động tính toán Next Send At dựa trên cron expression

---

## 🔄 CÁC LUỒNG NGHIỆP VỤ CHÍNH

### 1. **Luồng đăng nhập và xác thực**

```mermaid
graph TD
    A[User truy cập hệ thống] --> B[Nhập email/password]
    B --> C{Email có phải công ty?}
    C -->|Không| D[Từ chối - Chỉ nhân viên mới được truy cập]
    C -->|Có| E{User status ACTIVE?}
    E -->|Không| F[Từ chối - Account bị vô hiệu hóa]
    E -->|Có| G[Đăng nhập thành công]
    G --> H[Truy cập dashboard]
```

**Quy tắc**:
- Chỉ email @company.com và @yourcompany.com mới được đăng nhập
- User phải có status ACTIVE
- Password được mã hóa bằng BCrypt

### 2. **Luồng tạo và quản lý Email Template**

```mermaid
graph TD
    A[User tạo template mới] --> B[Nhập Name, Subject, Body]
    B --> C{Tên template đã tồn tại?}
    C -->|Có| D[Thông báo lỗi - Tên đã tồn tại]
    C -->|Không| E[Validate nội dung]
    E --> F[Lưu template]
    F --> G[Gán Created By = Current User]
    G --> H[Template được tạo thành công]
    
    I[User chỉnh sửa template] --> J{User có quyền chỉnh sửa?}
    J -->|Không| K[Từ chối - Chỉ được sửa template của mình]
    J -->|Có| L[Cập nhật thông tin]
    
    M[User xóa template] --> N{Template đang được sử dụng?}
    N -->|Có| O[Từ chối - Template đang được dùng trong schedule]
    N -->|Không| P{User có quyền xóa?}
    P -->|Không| Q[Từ chối - Chỉ được xóa template của mình]
    P -->|Có| R[Xóa template]
```

**Quy tắc**:
- User chỉ có thể xem/sửa/xóa template do mình tạo + system templates (chỉ xem)
- Tên template phải unique trong phạm vi templates mà user có thể truy cập
- Không được xóa template đang được sử dụng trong schedule

### 3. **Luồng tạo và quản lý Email Schedule**

```mermaid
graph TD
    A[User tạo schedule mới] --> B[Chọn template]
    B --> C[Nhập thông tin schedule]
    C --> D[Chọn frequency: Daily/Weekly/Monthly/Cron]
    D --> E{Cron expression hợp lệ?}
    E -->|Không| F[Auto-generate dựa trên frequency]
    E -->|Có| G[Sử dụng cron được nhập]
    F --> G
    G --> H[Validate email người nhận]
    H --> I{Email hợp lệ?}
    I -->|Không| J[Thông báo lỗi]
    I -->|Có| K[Tính Next Send Time]
    K --> L[Lưu schedule]
    L --> M[Schedule được tạo thành công]
```

**Mapping Frequency -> Cron Expression**:
- **DAILY**: `0 0 9 * * ?` (9:00 AM mỗi ngày)
- **WEEKLY**: `0 0 9 ? * MON` (9:00 AM mỗi thứ hai)
- **MONTHLY**: `0 0 9 1 * ?` (9:00 AM ngày 1 mỗi tháng)

### 4. **Luồng gửi email tự động**

```mermaid
graph TD
    A[Scheduled Job chạy mỗi phút] --> B[Tìm schedules sẵn sàng gửi]
    B --> C{Có schedule nào cần gửi?}
    C -->|Không| D[Chờ đến lần chạy tiếp theo]
    C -->|Có| E[Lặp qua từng schedule]
    E --> F{Schedule ACTIVE?}
    F -->|Không| G[Bỏ qua schedule này]
    F -->|Có| H{Đã gửi trong 1 phút qua?}
    H -->|Có| I[Bỏ qua để tránh gửi trùng]
    H -->|Không| J[Tạo email content]
    J --> K[Gửi email]
    K --> L{Gửi thành công?}
    L -->|Không| M[Log lỗi]
    L -->|Có| N[Cập nhật Last Sent At]
    N --> O[Tính Next Send At]
    O --> P[Lưu thông tin]
    G --> Q[Xử lý schedule tiếp theo]
    M --> Q
    P --> Q
    Q --> R{Còn schedule nào?}
    R -->|Có| E
    R -->|Không| S[Hoàn thành chu kỳ]
```

**Quy tắc**:
- Job chạy mỗi phút một lần
- Chỉ gửi schedule ACTIVE
- Kiểm tra để tránh gửi trùng (< 1 phút)
- Tự động tính toán thời gian gửi tiếp theo

### 5. **Luồng gửi email test/preview**

```mermaid
graph TD
    A[User muốn test template] --> B[Chọn template]
    B --> C[Nhập email nhận test]
    C --> D{Email hợp lệ?}
    D -->|Không| E[Thông báo lỗi format]
    F --> G[Thêm thông báo đây là email test]
    G --> H[Gửi email]
    H --> I{Gửi thành công?}
    I -->|Không| J[Thông báo lỗi gửi]
    I -->|Có| K[Thông báo gửi thành công]
```

---

## 📊 QUY TẮC NGHIỆP VỤ CHI TIẾT

### 1. **Quy tắc về User và Authentication**

| Quy tắc | Mô tả | Xử lý vi phạm |
|---------|-------|---------------|
| BR001 | Email phải thuộc domain công ty (@company.com, @yourcompany.com) | Từ chối đăng nhập |
| BR002 | User phải có status ACTIVE | Từ chối đăng nhập |
| BR003 | Email phải unique trong hệ thống | Thông báo lỗi khi đăng ký |
| BR004 | Password tối thiểu 6 ký tự | Validation error |

### 2. **Quy tắc về Email Templates**

| Quy tắc | Mô tả | Xử lý vi phạm |
|---------|-------|---------------|
| BR011 | Tên template phải unique trong phạm vi user có thể truy cập | Thông báo lỗi |
| BR012 | Chỉ được chỉnh sửa template do mình tạo | Từ chối với lỗi permission |
| BR013 | Không được xóa template đang được sử dụng | Thông báo lỗi |
| BR014 | System templates chỉ xem được, không sửa/xóa được | Ẩn nút edit/delete |
| BR015 | Template name, subject, body không được để trống | Validation error |

### 3. **Quy tắc về Email Schedules**

| Quy tắc | Mô tả | Xử lý vi phạm |
|---------|-------|---------------|
| BR021 | Cron expression phải hợp lệ | Auto-generate hoặc báo lỗi |
| BR022 | Email người nhận phải đúng format | Validation error |
| BR023 | Chỉ schedule ACTIVE mới được gửi tự động | Bỏ qua schedule INACTIVE |
| BR024 | Template phải tồn tại và user có quyền truy cập | Validation error |
| BR025 | User chỉ xem/sửa được schedule do mình tạo | Lọc theo created_by_email |

### 4. **Quy tắc về Email Sending**

| Quy tắc | Mô tả | Xử lý vi phạm |
|---------|-------|---------------|
| BR031 | Chỉ gửi email từ address của người tạo schedule | Set FROM field |
| BR032 | Không gửi email nếu đã gửi trong vòng 1 phút | Bỏ qua để tránh spam |
| BR033 | Email test có prefix [PREVIEW TEST] và thông báo | Thêm markup warning |
| BR034 | Log tất cả hoạt động gửi email | Ghi log success/error |
| BR035 | Tự động tính Next Send Time sau khi gửi | Cập nhật database |

---

## 🎯 CÁC TRƯỜNG HỢP SỬ DỤNG (USE CASES)

### UC001: Đăng nhập vào hệ thống
**Actor**: Nhân viên công ty  
**Precondition**: User có account với email công ty  
**Main Flow**:
1. User truy cập trang login
2. Nhập email và password
3. Hệ thống validate email thuộc domain công ty
4. Hệ thống xác thực password
5. Hệ thống kiểm tra user status = ACTIVE
6. Đăng nhập thành công, chuyển đến dashboard

**Alternative Flow**:
- 3a. Email không thuộc domain công ty → Thông báo lỗi
- 4a. Password sai → Thông báo lỗi
- 5a. User status INACTIVE → Thông báo account bị khóa

### UC002: Tạo Email Template mới
**Actor**: Nhân viên công ty  
**Precondition**: User đã đăng nhập  
**Main Flow**:
1. User truy cập trang Templates
2. Click "Tạo template mới"
3. Nhập Name, Subject, Body
4. Hệ thống validate tên template chưa tồn tại
5. Hệ thống validate required fields
6. Lưu template với created_by = current user
7. Thông báo tạo thành công

**Alternative Flow**:
- 4a. Tên template đã tồn tại → Thông báo lỗi
- 5a. Thiếu thông tin bắt buộc → Validation error

### UC003: Tạo Email Schedule
**Actor**: Nhân viên công ty  
**Precondition**: User đã đăng nhập và có ít nhất 1 template  
**Main Flow**:
1. User truy cập trang Schedules
2. Click "Tạo schedule mới"
3. Chọn template từ dropdown
4. Nhập tên schedule
5. Chọn frequency (Daily/Weekly/Monthly) hoặc nhập custom cron
6. Nhập email người nhận
7. Hệ thống generate/validate cron expression
8. Hệ thống validate email format
9. Tính toán Next Send Time
10. Lưu schedule với status = ACTIVE
11. Thông báo tạo thành công

### UC004: Gửi Email Test
**Actor**: Nhân viên công ty  
**Precondition**: User đã đăng nhập  
**Main Flow**:
1. User xem chi tiết template
2. Click "Send Test Email"
3. Nhập email người nhận test
4. Hệ thống tạo email với prefix [PREVIEW TEST]
5. Thêm warning notice vào email body
6. Gửi email
7. Thông báo kết quả gửi

### UC005: Hệ thống gửi Email tự động
**Actor**: Hệ thống  
**Precondition**: Có schedule đã đến thời gian gửi  
**Main Flow**:
1. Scheduled job chạy mỗi phút
2. Query các schedule có Next Send Time <= hiện tại
3. Lọc schedule có status = ACTIVE
4. Với mỗi schedule:
   - Kiểm tra chưa gửi trong 1 phút qua
   - Tạo email content từ template
   - Gửi email với FROM = created_by_email
   - Cập nhật Last Sent At = hiện tại
   - Tính toán Next Send At từ cron expression
   - Lưu vào database
5. Log kết quả gửi

---

## 📈 METRICS VÀ KPIs

### 1. **Metrics theo dõi**
- Tổng số templates: System + User templates
- Templates đang được sử dụng vs chưa sử dụng
- Tổng số schedules: Active vs Inactive
- Phân bố frequency: Daily/Weekly/Monthly/Cron
- Số email gửi thành công/thất bại
- Email được gửi hôm nay

### 2. **Dashboard Statistics**
```sql
-- Template Stats
SELECT 
  COUNT(*) as total_templates,
  COUNT(CASE WHEN is_system = true THEN 1 END) as system_templates,
  COUNT(CASE WHEN is_system = false THEN 1 END) as user_templates

-- Schedule Stats  
SELECT 
  COUNT(*) as total_schedules,
  COUNT(CASE WHEN status = 'ACTIVE' THEN 1 END) as active_schedules,
  COUNT(CASE WHEN type = 'DAILY' THEN 1 END) as daily_schedules,
  COUNT(CASE WHEN type = 'WEEKLY' THEN 1 END) as weekly_schedules,
  COUNT(CASE WHEN type = 'MONTHLY' THEN 1 END) as monthly_schedules
```

---

## 🔐 SECURITY VÀ PERMISSIONS

### 1. **Authentication & Authorization**
- **Authentication**: Email/Password với BCrypt hashing
- **Session Management**: Spring Security session
- **Role-based**: Tất cả user đều có role USER, chỉ khác biệt bởi email domain

### 2. **Data Access Control**
- **Templates**: User chỉ thấy own templates + system templates
- **Schedules**: User chỉ thấy schedules do mình tạo (filter by created_by_email)
- **Email Sending**: Chỉ user với email công ty mới được gửi

### 3. **Input Validation**
- Email format validation
- Cron expression validation  
- XSS protection với Thymeleaf escaping
- SQL Injection prevention với JPA

---

## 🏗️ TECHNICAL ARCHITECTURE

### 1. **Technology Stack**
- **Backend**: Spring Boot 3.1.0 + Spring MVC + Spring Security
- **Database**: H2 (development) / PostgreSQL (production)
- **Email**: JavaMailSender + SMTP
- **Scheduling**: Spring @Scheduled + Cron expressions
- **Frontend**: Thymeleaf + Bootstrap 5 + jQuery

### 2. **System Components**
```
Controllers (Web Layer)
├── AuthController - Login/Logout/Register
├── HomeController - Dashboard
├── EmailTemplateController - Template CRUD
└── EmailScheduleController - Schedule CRUD

Services (Business Layer)  
├── UserService - User management
├── EmailTemplateService - Template business logic
├── EmailScheduleService - Schedule business logic
├── EmailSendingService - Email sending logic
├── EmailSchedulingService - Background scheduler
└── CronExpressionService - Cron utilities

Repositories (Data Layer)
├── UserRepository
├── EmailTemplateRepository 
└── EmailScheduleRepository

Entities (Domain Layer)
├── User
├── EmailTemplate
└── EmailSchedule
```

---

## 📋 SAMPLE DATA

### 1. **Users**
```
- an.nguyen@company.com (Active)
- binh.tran@company.com (Active)  
- cuong.le@yourcompany.com (Active)
- dung.pham@company.com (Inactive)
- em.hoang@yourcompany.com (Active)
- hoa.vo@company.com (Active)
```

### 2. **System Templates**
- Welcome Email - Chào mừng user mới
- Weekly Newsletter - Bản tin hàng tuần
- Monthly Report - Báo cáo tháng
- Task Reminder - Nhắc nhở công việc
- System Maintenance - Thông báo bảo trì

### 3. **Sample Schedules**
- Daily Welcome Email (9:00 AM daily)
- Weekly Newsletter (9:00 AM Monday)  
- Monthly Report (9:00 AM 1st day of month)
- Daily Task Reminder (8:00 AM daily, INACTIVE)
- Weekly Maintenance Notice (10:00 AM Friday)

---

## 🎉 CONCLUSION

Hệ thống Email Management được thiết kế với các nguyên tắc:

✅ **Security First**: Chỉ nhân viên công ty mới được sử dụng  
✅ **User-Centric**: Mỗi user quản lý templates/schedules riêng  
✅ **Automation**: Gửi email tự động theo lịch đã định  
✅ **Flexibility**: Hỗ trợ multiple frequency types và custom cron  
✅ **Reliability**: Error handling và logging toàn diện  
✅ **User Experience**: Giao diện thân thiện với validation real-time  

Hệ thống đáp ứng đầy đủ yêu cầu nghiệp vụ tự động hóa email marketing và communication nội bộ doanh nghiệp.

---

*Document Version: 1.0*  
*Last Updated: September 2025*  
*Author: Development Team*
