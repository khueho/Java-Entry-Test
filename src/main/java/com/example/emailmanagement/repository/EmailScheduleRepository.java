package com.example.emailmanagement.repository;

import com.example.emailmanagement.entity.EmailSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailScheduleRepository extends JpaRepository<EmailSchedule, Long> {

    /**
     * Tìm tất cả schedule đang hoạt động
     */
    List<EmailSchedule> findByStatus(EmailSchedule.Status status);

    /**
     * Tìm schedule theo user tạo
     */
    List<EmailSchedule> findByCreatedByEmail(String createdByEmail);

    /**
     * Tìm schedule theo user tạo và trạng thái
     */
    List<EmailSchedule> findByCreatedByEmailAndStatus(String createdByEmail, EmailSchedule.Status status);

    /**
     * Tìm schedule theo user tạo với phân trang
     */
    Page<EmailSchedule> findByCreatedByEmail(String createdByEmail, Pageable pageable);

    /**
     * Tìm schedule theo template ID
     */
    List<EmailSchedule> findByTemplateId(Long templateId);

    /**
     * Tìm schedule theo template ID và trạng thái hoạt động
     */
    List<EmailSchedule> findByTemplateIdAndStatus(Long templateId, EmailSchedule.Status status);

    /**
     * Tìm schedule theo tần suất
     */
    List<EmailSchedule> findByType(EmailSchedule.Type type);

    /**
     * Tìm schedule theo tần suất và trạng thái hoạt động
     */
    List<EmailSchedule> findByTypeAndStatus(EmailSchedule.Type type, EmailSchedule.Status status);

    /**
     * Tìm schedule cần gửi (đã đến thời gian gửi tiếp theo)
     * Thêm logic để tránh gửi email liên tục trong cùng 1 phút
     */
    @Query("SELECT s FROM EmailSchedule s JOIN FETCH s.template WHERE s.status = 'ACTIVE' AND " +
           "(s.nextSendAt IS NULL OR s.nextSendAt <= :currentTime) AND " +
           "(s.lastSentAt IS NULL OR s.lastSentAt < :oneMinuteAgo)")
    List<EmailSchedule> findSchedulesReadyToSend(@Param("currentTime") LocalDateTime currentTime, 
                                                @Param("oneMinuteAgo") LocalDateTime oneMinuteAgo);

    /**
     * Tìm kiếm schedule theo tên template hoặc recipients
     */
    @Query("SELECT s FROM EmailSchedule s JOIN FETCH s.template WHERE " +
           "LOWER(s.template.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.receiverEmail) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<EmailSchedule> findByTemplateNameOrRecipientsContainingIgnoreCase(
            @Param("keyword") String keyword, 
            Pageable pageable);

    /**
     * Tìm kiếm schedule theo user và keyword
     */
    @Query("SELECT s FROM EmailSchedule s JOIN FETCH s.template WHERE " +
           "s.createdByEmail = :userEmail AND (" +
           "LOWER(s.template.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.receiverEmail) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<EmailSchedule> findByCreatedByEmailAndKeyword(
            @Param("userEmail") String userEmail,
            @Param("keyword") String keyword, 
            Pageable pageable);

    /**
     * Cập nhật thời gian gửi cuối cùng và thời gian gửi tiếp theo
     */
    @Modifying
    @Transactional
    @Query("UPDATE EmailSchedule s SET s.lastSentAt = :lastSentAt, s.nextSendAt = :nextSendAt " +
           "WHERE s.id = :scheduleId")
    void updateSendTimes(@Param("scheduleId") Long scheduleId,
                        @Param("lastSentAt") LocalDateTime lastSentAt,
                        @Param("nextSendAt") LocalDateTime nextSendAt);

    /**
     * Kích hoạt/vô hiệu hóa schedule
     */
    @Modifying
    @Transactional
    @Query("UPDATE EmailSchedule s SET s.status = :status WHERE s.id = :scheduleId")
    void updateActiveStatus(@Param("scheduleId") Long scheduleId, @Param("status") EmailSchedule.Status status);

    /**
     * Xóa tất cả schedule của một template
     */
    @Modifying
    @Transactional
    void deleteByTemplateId(Long templateId);

    /**
     * Đếm số lượng schedule đang hoạt động
     */
    long countByStatus(EmailSchedule.Status status);

    /**
     * Đếm số lượng schedule theo tần suất
     */
    long countByType(EmailSchedule.Type type);

    /**
     * Tìm schedule được tạo trong khoảng thời gian
     */
    @Query("SELECT s FROM EmailSchedule s WHERE s.createdAt BETWEEN :startDate AND :endDate")
    List<EmailSchedule> findSchedulesCreatedBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Tìm schedule chưa bao giờ được gửi
     */
    @Query("SELECT s FROM EmailSchedule s WHERE s.lastSentAt IS NULL AND s.status = 'ACTIVE'")
    List<EmailSchedule> findNeverSentSchedules();

    /**
     * Tìm schedule được gửi gần đây nhất
     */
    @Query("SELECT s FROM EmailSchedule s WHERE s.lastSentAt IS NOT NULL " +
           "ORDER BY s.lastSentAt DESC")
    List<EmailSchedule> findRecentlySentSchedules(Pageable pageable);
}
