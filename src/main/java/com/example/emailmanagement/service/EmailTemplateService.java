package com.example.emailmanagement.service;

import com.example.emailmanagement.entity.EmailTemplate;
import com.example.emailmanagement.entity.User;
import com.example.emailmanagement.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EmailTemplateService {

    private final EmailTemplateRepository templateRepository;

    @Autowired
    public EmailTemplateService(EmailTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    /**
     * Tạo template mới
     */
    public EmailTemplate createTemplate(EmailTemplate template) {
        // Kiểm tra tên template đã tồn tại chưa trong phạm vi user hiện tại
        User currentUser = getCurrentUser();
        if (isTemplateNameExistsForUser(template.getName(), currentUser)) {
            throw new IllegalArgumentException("Template with name '" + template.getName() + "' already exists");
        }
        
        // Set người tạo template
        template.setCreatedBy(currentUser);
        template.setSystem(false); // User templates are not system templates
        
        return templateRepository.save(template);
    }

    /**
     * Cập nhật template
     */
    public EmailTemplate updateTemplate(Long id, EmailTemplate updatedTemplate) {
        EmailTemplate existingTemplate = getTemplateById(id);
        User currentUser = getCurrentUser();
        
        // Kiểm tra quyền chỉnh sửa
        if (!existingTemplate.canBeEditedBy(currentUser)) {
            throw new IllegalArgumentException("You do not have permission to edit this template");
        }
        
        // Kiểm tra tên template mới có trùng với template khác không (trong phạm vi user hiện tại)
        if (!existingTemplate.getName().equalsIgnoreCase(updatedTemplate.getName()) &&
            isTemplateNameExistsForUser(updatedTemplate.getName(), currentUser)) {
            throw new IllegalArgumentException("Template with name '" + updatedTemplate.getName() + "' already exists");
        }

        existingTemplate.setName(updatedTemplate.getName());
        existingTemplate.setSubject(updatedTemplate.getSubject());
        existingTemplate.setBody(updatedTemplate.getBody());
        
        return templateRepository.save(existingTemplate);
    }

    /**
     * Xóa template
     */
    public void deleteTemplate(Long id) {
        EmailTemplate template = getTemplateById(id);
        User currentUser = getCurrentUser();
        
        // Kiểm tra quyền xóa
        if (!template.canBeEditedBy(currentUser)) {
            throw new IllegalArgumentException("You do not have permission to delete this template");
        }
        
        // Kiểm tra template có đang được sử dụng không
        if (template.isInUse()) {
            throw new IllegalStateException("Cannot delete template that is currently being used in schedules");
        }
        
        templateRepository.delete(template);
    }

    /**
     * Lấy template theo ID
     */
    @Transactional(readOnly = true)
    public EmailTemplate getTemplateById(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Template not found with ID: " + id));
    }

    /**
     * Lấy tất cả template cho user hiện tại (templates của user + system templates)
     */
    @Transactional(readOnly = true)
    public List<EmailTemplate> getAllTemplates() {
        User currentUser = getCurrentUser();
        return templateRepository.findTemplatesForUser(currentUser.getId());
    }

    /**
     * Tìm kiếm template với phân trang cho user hiện tại
     */
    @Transactional(readOnly = true)
    public Page<EmailTemplate> searchTemplates(String keyword, Pageable pageable) {
        User currentUser = getCurrentUser();
        if (keyword == null || keyword.trim().isEmpty()) {
            return templateRepository.findTemplatesForUser(currentUser.getId(), pageable);
        }
        return templateRepository.findTemplatesForUserWithSearch(currentUser.getId(), keyword.trim(), pageable);
    }

    /**
     * Lấy template theo tên
     */
    @Transactional(readOnly = true)
    public Optional<EmailTemplate> getTemplateByName(String name) {
        return templateRepository.findByNameIgnoreCase(name);
    }

    /**
     * Kiểm tra template có tồn tại không
     */
    @Transactional(readOnly = true)
    public boolean templateExists(String name) {
        return templateRepository.existsByNameIgnoreCase(name);
    }

    /**
     * Lấy danh sách template chưa được sử dụng
     */
    @Transactional(readOnly = true)
    public List<EmailTemplate> getUnusedTemplates() {
        return templateRepository.findUnusedTemplates();
    }

    /**
     * Lấy danh sách template đang được sử dụng
     */
    @Transactional(readOnly = true)
    public List<EmailTemplate> getUsedTemplates() {
        return templateRepository.findUsedTemplates();
    }

    /**
     * Đếm số lượng schedule sử dụng template
     */
    @Transactional(readOnly = true)
    public long countSchedulesByTemplate(Long templateId) {
        return templateRepository.countSchedulesByTemplateId(templateId);
    }

    /**
     * Kiểm tra template có thể xóa được không
     */
    @Transactional(readOnly = true)
    public boolean canDeleteTemplate(Long templateId) {
        return countSchedulesByTemplate(templateId) == 0;
    }

    /**
     * Lấy thống kê template
     */
    @Transactional(readOnly = true)
    public TemplateStats getTemplateStats() {
        long totalTemplates = templateRepository.count();
        long usedTemplates = templateRepository.findUsedTemplates().size();
        long unusedTemplates = templateRepository.findUnusedTemplates().size();
        
        return new TemplateStats(totalTemplates, usedTemplates, unusedTemplates);
    }

    /**
     * Lấy user hiện tại đang đăng nhập
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            return (User) auth.getPrincipal();
        }
        throw new IllegalStateException("Current authenticated user not found");
    }

    /**
     * Kiểm tra tên template có tồn tại cho user hiện tại không
     */
    private boolean isTemplateNameExistsForUser(String templateName, User user) {
        // Lấy tất cả templates mà user có thể truy cập (own + system)
        List<EmailTemplate> userTemplates = templateRepository.findTemplatesForUser(user.getId());
        return userTemplates.stream()
                .anyMatch(t -> t.getName().equalsIgnoreCase(templateName));
    }

    /**
     * Lấy templates của user hiện tại (không bao gồm system templates)
     */
    @Transactional(readOnly = true)
    public List<EmailTemplate> getCurrentUserTemplates() {
        User currentUser = getCurrentUser();
        return templateRepository.findTemplatesByUser(currentUser.getId());
    }

    /**
     * Lấy system templates
     */
    @Transactional(readOnly = true)
    public List<EmailTemplate> getSystemTemplates() {
        return templateRepository.findSystemTemplates();
    }

    /**
     * Class chứa thống kê template
     */
    public static class TemplateStats {
        private final long totalTemplates;
        private final long usedTemplates;
        private final long unusedTemplates;

        public TemplateStats(long totalTemplates, long usedTemplates, long unusedTemplates) {
            this.totalTemplates = totalTemplates;
            this.usedTemplates = usedTemplates;
            this.unusedTemplates = unusedTemplates;
        }

        public long getTotalTemplates() { return totalTemplates; }
        public long getUsedTemplates() { return usedTemplates; }
        public long getUnusedTemplates() { return unusedTemplates; }
    }
}
