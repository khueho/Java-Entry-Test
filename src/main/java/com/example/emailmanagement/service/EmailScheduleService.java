package com.example.emailmanagement.service;

import com.example.emailmanagement.entity.EmailSchedule;
import com.example.emailmanagement.entity.EmailTemplate;
import com.example.emailmanagement.entity.User;
import com.example.emailmanagement.repository.EmailScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EmailScheduleService {

    private final EmailScheduleRepository scheduleRepository;
    private final EmailTemplateService templateService;
    private final CronExpressionService cronExpressionService;
    private final UserService userService;

    @Autowired
    public EmailScheduleService(EmailScheduleRepository scheduleRepository,
                               EmailTemplateService templateService,
                               CronExpressionService cronExpressionService,
                               UserService userService) {
        this.scheduleRepository = scheduleRepository;
        this.templateService = templateService;
        this.cronExpressionService = cronExpressionService;
        this.userService = userService;
    }

    /**
     * Tạo schedule mới
     */
    public EmailSchedule createSchedule(EmailSchedule schedule) {
        // Kiểm tra quyền người dùng
        validateUserPermission();
        
        // Lưu thông tin người tạo schedule
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            schedule.setCreatedByEmail(user.getEmail());
            schedule.setCreatedByName(user.getName());
        }
        
        // Validate template exists
        EmailTemplate template = templateService.getTemplateById(schedule.getTemplate().getId());
        schedule.setTemplate(template);

        // Generate cron expression if not provided
        if (schedule.getCronExpression() == null || schedule.getCronExpression().trim().isEmpty()) {
            String cronExpression = cronExpressionService.generateCronExpression(schedule.getType());
            schedule.setCronExpression(cronExpression);
        }

        // Validate cron expression
        if (!cronExpressionService.isValidCronExpression(schedule.getCronExpression())) {
            throw new IllegalArgumentException("Invalid cron expression: " + schedule.getCronExpression());
        }

        // Calculate next send time
        LocalDateTime nextSendTime = cronExpressionService.calculateNextSendTime(
                schedule.getCronExpression(), LocalDateTime.now());
        schedule.setNextSendAt(nextSendTime);

        // Validate receiver email
        if (schedule.getReceiverEmail() == null || schedule.getReceiverEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver email cannot be empty");
        }

        return scheduleRepository.save(schedule);
    }

    /**
     * Cập nhật schedule
     */
    public EmailSchedule updateSchedule(Long id, EmailSchedule updatedSchedule) {
        EmailSchedule existingSchedule = getScheduleById(id);

        // Update template if changed
        if (updatedSchedule.getTemplate() != null && updatedSchedule.getTemplate().getId() != null) {
            EmailTemplate template = templateService.getTemplateById(updatedSchedule.getTemplate().getId());
            existingSchedule.setTemplate(template);
        }

        // Update frequency and regenerate cron if needed
        if (updatedSchedule.getType() != null) {
            existingSchedule.setType(updatedSchedule.getType());
            
            // Regenerate cron expression if not provided or invalid
            if (updatedSchedule.getCronExpression() == null || 
                updatedSchedule.getCronExpression().trim().isEmpty()) {
                String cronExpression = cronExpressionService.generateCronExpression(updatedSchedule.getType());
                existingSchedule.setCronExpression(cronExpression);
            } else {
                existingSchedule.setCronExpression(updatedSchedule.getCronExpression());
            }
        }

        // Validate cron expression
        if (!cronExpressionService.isValidCronExpression(existingSchedule.getCronExpression())) {
            throw new IllegalArgumentException("Invalid cron expression: " + existingSchedule.getCronExpression());
        }

        // Update recipients
        if (updatedSchedule.getReceiverEmail() != null) {
            if (updatedSchedule.getReceiverEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Receiver email cannot be empty");
            }
            existingSchedule.setReceiverEmail(updatedSchedule.getReceiverEmail());
        }

        // Update active status
        if (updatedSchedule.getStatus() != null) {
            existingSchedule.setStatus(updatedSchedule.getStatus());
        }

        // Recalculate next send time
        LocalDateTime nextSendTime = cronExpressionService.calculateNextSendTime(
                existingSchedule.getCronExpression(), LocalDateTime.now());
        existingSchedule.setNextSendAt(nextSendTime);

        return scheduleRepository.save(existingSchedule);
    }

    /**
     * Xóa schedule
     */
    public void deleteSchedule(Long id) {
        EmailSchedule schedule = getScheduleById(id);
        scheduleRepository.delete(schedule);
    }

    /**
     * Lấy schedule theo ID
     */
    @Transactional(readOnly = true)
    public EmailSchedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found with ID: " + id));
    }

    /**
     * Lấy schedule theo ID và kiểm tra quyền user
     */
    @Transactional(readOnly = true)
    public EmailSchedule getScheduleByIdForCurrentUser(Long id) {
        EmailSchedule schedule = getScheduleById(id);
        String userEmail = getCurrentUserEmail();
        
        // Admin có thể xem tất cả
        if (userEmail == null) {
            return schedule;
        }
        
        // User chỉ được xem schedule của mình
        if (schedule.getCreatedByEmail() == null || !schedule.getCreatedByEmail().equals(userEmail)) {
            throw new SecurityException("You do not have permission to access this schedule");
        }
        
        return schedule;
    }

    /**
     * Lấy tất cả schedule
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    /**
     * Lấy tất cả schedule của user hiện tại
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getAllSchedulesForCurrentUser() {
        String userEmail = getCurrentUserEmail();
        if (userEmail == null) {
            return scheduleRepository.findAll(); // Fallback cho admin hoặc system
        }
        return scheduleRepository.findByCreatedByEmail(userEmail);
    }

    /**
     * Lấy schedule đang hoạt động
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getActiveSchedules() {
        return scheduleRepository.findByStatus(EmailSchedule.Status.ACTIVE);
    }

    /**
     * Tìm kiếm schedule với phân trang
     */
    @Transactional(readOnly = true)
    public Page<EmailSchedule> searchSchedules(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return scheduleRepository.findAll(pageable);
        }
        return scheduleRepository.findByTemplateNameOrRecipientsContainingIgnoreCase(keyword.trim(), pageable);
    }

    /**
     * Tìm kiếm schedule của user hiện tại với phân trang
     */
    @Transactional(readOnly = true)
    public Page<EmailSchedule> searchSchedulesForCurrentUser(String keyword, Pageable pageable) {
        String userEmail = getCurrentUserEmail();
        if (userEmail == null) {
            return searchSchedules(keyword, pageable); // Fallback cho admin
        }
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return scheduleRepository.findByCreatedByEmail(userEmail, pageable);
        }
        return scheduleRepository.findByCreatedByEmailAndKeyword(userEmail, keyword.trim(), pageable);
    }

    /**
     * Lấy schedule theo template
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getSchedulesByTemplate(Long templateId) {
        return scheduleRepository.findByTemplateId(templateId);
    }

    /**
     * Lấy schedule theo tần suất
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getSchedulesByType(EmailSchedule.Type type) {
        return scheduleRepository.findByType(type);
    }

    /**
     * Lấy schedule cần gửi
     */
    @Transactional(readOnly = true)
    public List<EmailSchedule> getSchedulesReadyToSend() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneMinuteAgo = now.minusMinutes(1);
        return scheduleRepository.findSchedulesReadyToSend(now, oneMinuteAgo);
    }

    /**
     * Kích hoạt/vô hiệu hóa schedule
     */
    public void toggleScheduleStatus(Long id) {
        EmailSchedule schedule = getScheduleById(id);
        schedule.setStatus(schedule.getStatus() == EmailSchedule.Status.ACTIVE ? EmailSchedule.Status.INACTIVE : EmailSchedule.Status.ACTIVE);
        scheduleRepository.save(schedule);
    }

    /**
     * Kích hoạt schedule
     */
    public void activateSchedule(Long id) {
        EmailSchedule schedule = getScheduleById(id);
        schedule.setStatus(EmailSchedule.Status.ACTIVE);
        scheduleRepository.save(schedule);
    }

    /**
     * Vô hiệu hóa schedule
     */
    public void deactivateSchedule(Long id) {
        EmailSchedule schedule = getScheduleById(id);
        schedule.setStatus(EmailSchedule.Status.INACTIVE);
        scheduleRepository.save(schedule);
    }

    /**
     * Cập nhật thời gian gửi sau khi gửi email thành công
     */
    public void updateSendTimes(Long scheduleId, LocalDateTime lastSentAt, LocalDateTime nextSendAt) {
        scheduleRepository.updateSendTimes(scheduleId, lastSentAt, nextSendAt);
    }

    /**
     * Tính toán lại thời gian gửi tiếp theo cho schedule
     */
    public void recalculateNextSendTime(Long scheduleId) {
        EmailSchedule schedule = getScheduleById(scheduleId);
        LocalDateTime nextSendTime = cronExpressionService.calculateNextSendTime(
                schedule.getCronExpression(), LocalDateTime.now());
        schedule.setNextSendAt(nextSendTime);
        scheduleRepository.save(schedule);
    }

    /**
     * Lấy thống kê schedule toàn hệ thống (cho admin)
     */
    @Transactional(readOnly = true)
    public ScheduleStats getScheduleStats() {
        long totalSchedules = scheduleRepository.count();
        long activeSchedules = scheduleRepository.countByStatus(EmailSchedule.Status.ACTIVE);
        long dailySchedules = scheduleRepository.countByType(EmailSchedule.Type.DAILY);
        long weeklySchedules = scheduleRepository.countByType(EmailSchedule.Type.WEEKLY);
        long monthlySchedules = scheduleRepository.countByType(EmailSchedule.Type.MONTHLY);
        
        return new ScheduleStats(totalSchedules, activeSchedules, 
                               dailySchedules, weeklySchedules, monthlySchedules);
    }

    /**
     * Lấy thống kê schedule của user hiện tại
     */
    @Transactional(readOnly = true)
    public ScheduleStats getScheduleStatsForCurrentUser() {
        String userEmail = getCurrentUserEmail();
        if (userEmail == null) {
            return getScheduleStats(); // Fallback cho admin
        }
        
        List<EmailSchedule> userSchedules = scheduleRepository.findByCreatedByEmail(userEmail);
        
        long totalSchedules = userSchedules.size();
        long activeSchedules = userSchedules.stream()
                .mapToLong(s -> s.getStatus() == EmailSchedule.Status.ACTIVE ? 1 : 0)
                .sum();
        long dailySchedules = userSchedules.stream()
                .mapToLong(s -> s.getType() == EmailSchedule.Type.DAILY ? 1 : 0)
                .sum();
        long weeklySchedules = userSchedules.stream()
                .mapToLong(s -> s.getType() == EmailSchedule.Type.WEEKLY ? 1 : 0)
                .sum();
        long monthlySchedules = userSchedules.stream()
                .mapToLong(s -> s.getType() == EmailSchedule.Type.MONTHLY ? 1 : 0)
                .sum();
        
        return new ScheduleStats(totalSchedules, activeSchedules, 
                               dailySchedules, weeklySchedules, monthlySchedules);
    }

    /**
     * Lấy email của user hiện tại đăng nhập
     */
    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            return user.getEmail();
        }
        return null; // Admin hoặc không có user đăng nhập
    }

    /**
     * Xóa tất cả schedule của template
     */
    public void deleteSchedulesByTemplate(Long templateId) {
        scheduleRepository.deleteByTemplateId(templateId);
    }

    /**
     * Class chứa thống kê schedule
     */
    public static class ScheduleStats {
        private final long totalSchedules;
        private final long activeSchedules;
        private final long dailySchedules;
        private final long weeklySchedules;
        private final long monthlySchedules;

        public ScheduleStats(long totalSchedules, long activeSchedules, 
                           long dailySchedules, long weeklySchedules, long monthlySchedules) {
            this.totalSchedules = totalSchedules;
            this.activeSchedules = activeSchedules;
            this.dailySchedules = dailySchedules;
            this.weeklySchedules = weeklySchedules;
            this.monthlySchedules = monthlySchedules;
        }

        public long getTotalSchedules() { return totalSchedules; }
        public long getActiveSchedules() { return activeSchedules; }
        public long getDailySchedules() { return dailySchedules; }
        public long getWeeklySchedules() { return weeklySchedules; }
        public long getMonthlySchedules() { return monthlySchedules; }
        public long getInactiveSchedules() { return totalSchedules - activeSchedules; }
    }

    /**
     * Kiểm tra quyền người dùng
     */
    private void validateUserPermission() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("User not logged in");
        }

        if (!(auth.getPrincipal() instanceof User)) {
            throw new SecurityException("Invalid user information");
        }

        User user = (User) auth.getPrincipal();
        if (!userService.canSendEmail(user.getEmail())) {
            throw new SecurityException("Only employees with company email are allowed to send emails");
        }
    }
}
