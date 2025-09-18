package com.example.emailmanagement.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Service để xử lý việc gửi email theo lịch tự động
 */
@Service
public class EmailSchedulingService {

    private static final Logger logger = LoggerFactory.getLogger(EmailSchedulingService.class);

    private final EmailSendingService emailSendingService;

    @Autowired
    public EmailSchedulingService(EmailSendingService emailSendingService) {
        this.emailSendingService = emailSendingService;
    }

    /**
     * Chạy mỗi phút để kiểm tra các schedule cần gửi email
     * Trong thực tế có thể điều chỉnh thành mỗi 5 phút hoặc 10 phút
     */
    @Scheduled(fixedRate = 60000) // 60 seconds = 1 minute
    public void processScheduledEmails() {
        try {
            logger.debug("Bắt đầu xử lý scheduled emails...");
            emailSendingService.processScheduledEmails();
            logger.debug("Hoàn thành xử lý scheduled emails");
        } catch (Exception e) {
            logger.error("Lỗi trong quá trình xử lý scheduled emails", e);
        }
    }

    /**
     * Chạy mỗi ngày lúc 0:00 để dọn dẹp dữ liệu (nếu cần)
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyCleanup() {
        try {
            logger.info("Bắt đầu daily cleanup...");
            // Có thể thêm logic dọn dẹp log cũ, cập nhật thống kê, etc.
            logger.info("Hoàn thành daily cleanup");
        } catch (Exception e) {
            logger.error("Lỗi trong quá trình daily cleanup", e);
        }
    }

    /**
     * Chạy mỗi giờ để cập nhật next send time cho các schedule
     */
    @Scheduled(fixedRate = 3600000) // 1 hour
    public void updateScheduleTimes() {
        try {
            logger.debug("Bắt đầu cập nhật schedule times...");
            // Logic cập nhật next send time nếu cần
            logger.debug("Hoàn thành cập nhật schedule times");
        } catch (Exception e) {
            logger.error("Lỗi trong quá trình cập nhật schedule times", e);
        }
    }
}
