package com.example.emailmanagement.repository;

import com.example.emailmanagement.entity.EmailTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    /**
     * Tìm template theo tên (case-insensitive)
     */
    Optional<EmailTemplate> findByNameIgnoreCase(String name);

    /**
     * Kiểm tra xem template có tồn tại với tên cho trước không
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Tìm kiếm template theo tên hoặc tiêu đề (có phân trang)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE " +
           "LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.subject) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<EmailTemplate> findByNameOrSubjectContainingIgnoreCase(
            @Param("keyword") String keyword, 
            Pageable pageable);

    /**
     * Lấy tất cả template không có schedule nào (không được sử dụng)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.schedules IS EMPTY")
    List<EmailTemplate> findUnusedTemplates();

    /**
     * Lấy template có schedule (đang được sử dụng)
     */
    @Query("SELECT DISTINCT t FROM EmailTemplate t WHERE t.schedules IS NOT EMPTY")
    List<EmailTemplate> findUsedTemplates();

    /**
     * Đếm số lượng schedule sử dụng template
     */
    @Query("SELECT COUNT(s) FROM EmailSchedule s WHERE s.template.id = :templateId")
    long countSchedulesByTemplateId(@Param("templateId") Long templateId);

    /**
     * Tìm template được tạo trong khoảng thời gian
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<EmailTemplate> findTemplatesCreatedBetween(
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate);

    /**
     * Lấy top template được sử dụng nhiều nhất
     */
    @Query("SELECT t, COUNT(s) as scheduleCount FROM EmailTemplate t " +
           "LEFT JOIN t.schedules s " +
           "GROUP BY t " +
           "ORDER BY scheduleCount DESC")
    List<Object[]> findMostUsedTemplates();

    /**
     * Tìm template theo user (template của user + system templates)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.isSystem = true OR t.createdBy.id = :userId ORDER BY t.createdAt DESC")
    List<EmailTemplate> findTemplatesForUser(@Param("userId") Long userId);

    /**
     * Tìm template theo user với phân trang
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.isSystem = true OR t.createdBy.id = :userId ORDER BY t.createdAt DESC")
    Page<EmailTemplate> findTemplatesForUser(@Param("userId") Long userId, Pageable pageable);

    /**
     * Tìm kiếm template theo keyword và user (template của user + system templates)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE " +
           "(t.isSystem = true OR t.createdBy.id = :userId) AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.subject) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<EmailTemplate> findTemplatesForUserWithSearch(@Param("userId") Long userId, 
                                                       @Param("keyword") String keyword, 
                                                       Pageable pageable);

    /**
     * Lấy template system (hiển thị cho tất cả users)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.isSystem = true ORDER BY t.createdAt DESC")
    List<EmailTemplate> findSystemTemplates();

    /**
     * Lấy template của user cụ thể (không bao gồm system templates)
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.createdBy.id = :userId ORDER BY t.createdAt DESC")
    List<EmailTemplate> findTemplatesByUser(@Param("userId") Long userId);

    /**
     * Đếm số template của user (không bao gồm system templates)
     */
    @Query("SELECT COUNT(t) FROM EmailTemplate t WHERE t.createdBy.id = :userId")
    long countTemplatesByUser(@Param("userId") Long userId);

    /**
     * Đếm số system templates
     */
    @Query("SELECT COUNT(t) FROM EmailTemplate t WHERE t.isSystem = true")
    long countSystemTemplates();
}
