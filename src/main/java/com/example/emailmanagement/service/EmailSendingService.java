package com.example.emailmanagement.service;

import com.example.emailmanagement.entity.EmailSchedule;
import com.example.emailmanagement.entity.EmailTemplate;
import com.example.emailmanagement.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmailSendingService {

    private static final Logger logger = LoggerFactory.getLogger(EmailSendingService.class);

    @Value("${email.enabled:true}")
    private boolean emailEnabled;

    private final JavaMailSender mailSender;
    private final EmailScheduleService scheduleService;
    private final CronExpressionService cronExpressionService;
    private final UserService userService;

    @Autowired
    public EmailSendingService(JavaMailSender mailSender,
                              EmailScheduleService scheduleService,
                              CronExpressionService cronExpressionService,
                              UserService userService) {
        this.mailSender = mailSender;
        this.scheduleService = scheduleService;
        this.cronExpressionService = cronExpressionService;
        this.userService = userService;
    }

    /**
     * Gửi email cho một schedule cụ thể
     */
    public boolean sendScheduledEmail(EmailSchedule schedule) {
        try {
            // Kiểm tra quyền người dùng (nếu có authentication context)
            validateUserPermissionIfAuthenticated();
            
            EmailTemplate template = schedule.getTemplate();
            String receiverEmail = schedule.getReceiverEmail();

            if (receiverEmail == null || receiverEmail.trim().isEmpty()) {
                logger.warn("Không có người nhận cho schedule ID: {}", schedule.getId());
                return false;
            }

            logger.info("Bắt đầu gửi email cho schedule ID: {} đến {}", 
                       schedule.getId(), receiverEmail);

            // Tạo email message
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Lấy thông tin người tạo schedule hoặc người đăng nhập hiện tại
            String userEmail = schedule.getCreatedByEmail() != null ? schedule.getCreatedByEmail() : getCurrentUserEmail();
            String userName = schedule.getCreatedByName() != null ? schedule.getCreatedByName() : getCurrentUserName();
            
            // Set FROM với tên người tạo schedule và email SMTP
            helper.setFrom(userEmail, userName + " (" + userEmail + ")");
            helper.setTo(receiverEmail);
            helper.setSubject(template.getSubject()); // Email thực tế KHÔNG có [PREVIEW]
            
            // Thêm thông tin người gửi vào đầu email
            String emailBody = "<div style='background: #f8f9fa; padding: 10px; margin-bottom: 20px; border-left: 4px solid #007bff;'>" +
                              "<small><strong>📧 Sent from:</strong> " + userName + " (" + userEmail + ")</small>" +
                              "</div>" + template.getBody();
            
            helper.setText(emailBody, true); // true for HTML content

            // Gửi email hoặc chỉ log trong môi trường dev
            if (emailEnabled) {
                mailSender.send(message);
                logger.info("Email đã gửi thực tế từ: {} đến: {}", userEmail, receiverEmail);
            } else {
                logger.info("DEV MODE: Email được giả lập gửi từ: {} đến: {} với subject: {}", 
                           userEmail, receiverEmail, template.getSubject());
            }

            // Cập nhật thời gian gửi
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime nextSendTime = cronExpressionService.calculateNextSendTime(
                    schedule.getCronExpression(), now);
            
            scheduleService.updateSendTimes(schedule.getId(), now, nextSendTime);

            logger.info("Gửi email thành công cho schedule ID: {}. Lần gửi tiếp theo: {}", 
                       schedule.getId(), nextSendTime);

            return true;

        } catch (MessagingException e) {
            logger.error("Lỗi tạo email message cho schedule ID: {}", schedule.getId(), e);
            return false;
        } catch (MailException e) {
            logger.error("Lỗi gửi email cho schedule ID: {}", schedule.getId(), e);
            return false;
        } catch (Exception e) {
            logger.error("Lỗi không xác định khi gửi email cho schedule ID: {}", schedule.getId(), e);
            return false;
        }
    }

    /**
     * Gửi email test
     */
    public boolean sendTestEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Lấy thông tin người đăng nhập
            String userEmail = getCurrentUserEmail();
            String userName = getCurrentUserName();
            
            helper.setFrom(userEmail, userName + " (" + userEmail + ")");
            helper.setTo(to);
            helper.setSubject(subject);
            
            // Thêm thông tin người gửi vào đầu email test
            String emailBody = "<div style='background: #f8f9fa; padding: 10px; margin-bottom: 20px; border-left: 4px solid #007bff;'>" +
                              "<small><strong>📧 Sent from:</strong> " + userName + " (" + userEmail + ")</small>" +
                              "</div>" + body;
            
            helper.setText(emailBody, true);

            // Gửi email hoặc chỉ log trong môi trường dev
            if (emailEnabled) {
                mailSender.send(message);
                logger.info("Gửi email test thành công từ: {} đến: {}", userEmail, to);
            } else {
                logger.info("DEV MODE: Email test được giả lập gửi từ: {} đến: {} với subject: {}", 
                           userEmail, to, subject);
            }
            
            return true;

        } catch (Exception e) {
            logger.error("Lỗi gửi email test đến: {}", to, e);
            return false;
        }
    }

    /**
     * Gửi email preview
     */
    public boolean sendPreviewEmail(String to, EmailTemplate template) {
        String subject = template.getSubject();
        String body = template.getBody();
        
        return sendTestEmail(to, subject, body);
    }

    /**
     * Kiểm tra tất cả schedule và gửi email cho những schedule đã đến thời gian
     */
    public void processScheduledEmails() {
        List<EmailSchedule> readySchedules = scheduleService.getSchedulesReadyToSend();
        
        logger.info("Tìm thấy {} schedule cần gửi email", readySchedules.size());

        for (EmailSchedule schedule : readySchedules) {
            try {
                if (schedule.isActive()) {
                    // Kiểm tra thêm để tránh gửi email quá sớm (double check)
                    if (schedule.getLastSentAt() != null && 
                        schedule.getLastSentAt().isAfter(LocalDateTime.now().minusMinutes(1))) {
                        logger.debug("Bỏ qua schedule ID: {} vì vừa mới gửi email (< 1 phút trước)", schedule.getId());
                        continue;
                    }
                    
                    boolean success = sendScheduledEmail(schedule);
                    if (success) {
                        logger.info("Đã gửi email thành công cho schedule ID: {}", schedule.getId());
                    } else {
                        logger.warn("Gửi email thất bại cho schedule ID: {}", schedule.getId());
                    }
                } else {
                    logger.debug("Bỏ qua schedule ID: {} vì đã bị vô hiệu hóa", schedule.getId());
                }
            } catch (Exception e) {
                logger.error("Lỗi xử lý schedule ID: {}", schedule.getId(), e);
            }
        }
    }

    /**
     * Validate email addresses
     */
    public boolean isValidEmailFormat(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Validate multiple email addresses
     */
    public ValidationResult validateRecipients(String recipients) {
        if (recipients == null || recipients.trim().isEmpty()) {
            return new ValidationResult(false, "Recipient list cannot be empty");
        }

        String[] emails = recipients.split("\\s*,\\s*");
        StringBuilder invalidEmails = new StringBuilder();
        int validCount = 0;

        for (String email : emails) {
            if (isValidEmailFormat(email.trim())) {
                validCount++;
            } else {
                if (invalidEmails.length() > 0) {
                    invalidEmails.append(", ");
                }
                invalidEmails.append(email.trim());
            }
        }

        if (invalidEmails.length() > 0) {
            return new ValidationResult(false, 
                "Invalid emails: " + invalidEmails.toString());
        }

        return new ValidationResult(true, 
            "All " + validCount + " emails are valid");
    }

    /**
     * Get email sending statistics
     */
    public EmailStats getEmailStats() {
        // This would typically query a database table for email logs
        // For now, return dummy data
        return new EmailStats(0, 0, 0);
    }

    /**
     * Validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
    }

    /**
     * Email statistics class
     */
    public static class EmailStats {
        private final long totalSent;
        private final long totalFailed;
        private final long sentToday;

        public EmailStats(long totalSent, long totalFailed, long sentToday) {
            this.totalSent = totalSent;
            this.totalFailed = totalFailed;
            this.sentToday = sentToday;
        }

        public long getTotalSent() { return totalSent; }
        public long getTotalFailed() { return totalFailed; }
        public long getSentToday() { return sentToday; }
        public long getSuccessRate() { 
            return totalSent + totalFailed > 0 ? (totalSent * 100 / (totalSent + totalFailed)) : 0; 
        }
    }

    /**
     * Kiểm tra quyền người dùng (chỉ khi có authentication context)
     */
    private void validateUserPermissionIfAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            if (!userService.canSendEmail(user.getEmail())) {
                throw new SecurityException("Only employees with company email are allowed to send emails");
            }
        }
        // Nếu không có authentication context (scheduled job), cho phép gửi email
    }

    /**
     * Lấy email của người dùng hiện tại đăng nhập
     */
    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            return user.getEmail();
        }
        // Fallback cho scheduled jobs hoặc khi không có user đăng nhập
        return "system@company.com";
    }

    /**
     * Lấy tên của người dùng hiện tại đăng nhập
     */
    private String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            return user.getName();
        }
        return "System";
    }

}
