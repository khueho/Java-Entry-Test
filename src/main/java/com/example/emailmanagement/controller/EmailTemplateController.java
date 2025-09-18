package com.example.emailmanagement.controller;

import com.example.emailmanagement.entity.EmailTemplate;
import com.example.emailmanagement.entity.User;
import com.example.emailmanagement.service.EmailTemplateService;
import com.example.emailmanagement.service.EmailSendingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/templates")
public class EmailTemplateController {

    private final EmailTemplateService templateService;
    private final EmailSendingService emailSendingService;

    @Autowired
    public EmailTemplateController(EmailTemplateService templateService,
                                 EmailSendingService emailSendingService) {
        this.templateService = templateService;
        this.emailSendingService = emailSendingService;
    }

    /**
     * Hiển thị danh sách template với phân trang và tìm kiếm
     */
    @GetMapping
    public String listTemplates(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "5") int size,
                               @RequestParam(defaultValue = "id") String sortBy,
                               @RequestParam(defaultValue = "desc") String sortDir,
                               @RequestParam(required = false) String search,
                               Model model) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EmailTemplate> templatesPage = templateService.searchTemplates(search, pageable);

        model.addAttribute("templatesPage", templatesPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", templatesPage.getTotalPages());
        model.addAttribute("totalElements", templatesPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("pageTitle", "Email Templates");

        return "email-templates/list";
    }

    /**
     * Hiển thị form tạo template mới
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("template", new EmailTemplate());
        model.addAttribute("pageTitle", "Create New Template");
        return "email-templates/form";
    }

    /**
     * Xử lý tạo template mới
     */
    @PostMapping("/new")
    public String createTemplate(@Valid @ModelAttribute("template") EmailTemplate template,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Create New Template");
            return "email-templates/form";
        }

        try {
            templateService.createTemplate(template);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Template '" + template.getName() + "' has been created successfully!");
            return "redirect:/templates";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Create New Template");
            return "email-templates/form";
        }
    }

    /**
     * Hiển thị chi tiết template
     */
    @GetMapping("/{id}")
    public String viewTemplate(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            EmailTemplate template = templateService.getTemplateById(id);
            User currentUser = getCurrentUser();
            
            // Kiểm tra quyền xem template
            if (!template.canBeViewedBy(currentUser)) {
                redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to view this template");
                return "redirect:/templates";
            }
            
            model.addAttribute("template", template);
            model.addAttribute("canEdit", template.canBeEditedBy(currentUser));
            model.addAttribute("canDelete", template.canBeEditedBy(currentUser) && templateService.canDeleteTemplate(id));
            model.addAttribute("scheduleCount", templateService.countSchedulesByTemplate(id));
            model.addAttribute("isSystemTemplate", template.isSystem());
            model.addAttribute("pageTitle", "Detail Template");
            return "email-templates/detail";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/templates";
        }
    }

    /**
     * Hiển thị form chỉnh sửa template
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            EmailTemplate template = templateService.getTemplateById(id);
            User currentUser = getCurrentUser();
            
            // Kiểm tra quyền chỉnh sửa
            if (!template.canBeEditedBy(currentUser)) {
                redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to edit this template");
                return "redirect:/templates/" + id;
            }
            
            model.addAttribute("template", template);
            model.addAttribute("pageTitle", "Edit Template");
            return "email-templates/form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/templates";
        }
    }

    /**
     * Xử lý cập nhật template
     */
    @PostMapping("/{id}/edit")
    public String updateTemplate(@PathVariable Long id,
                                @Valid @ModelAttribute("template") EmailTemplate template,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Template");
            return "email-templates/form";
        }

        try {
            templateService.updateTemplate(id, template);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Template '" + template.getName() + "' has been updated successfully!");
            return "redirect:/templates/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Edit Template");
            return "email-templates/form";
        }
    }

    /**
     * Xóa template
     */
    @PostMapping("/{id}/delete")
    public String deleteTemplate(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            EmailTemplate template = templateService.getTemplateById(id);
            String templateName = template.getName();
            templateService.deleteTemplate(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Template '" + templateName + "' has been deleted successfully!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/templates";
    }

    /**
     * Preview template
     */
    @GetMapping("/{id}/preview")
    public String previewTemplate(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            EmailTemplate template = templateService.getTemplateById(id);
            User currentUser = getCurrentUser();
            
            // Kiểm tra quyền xem template
            if (!template.canBeViewedBy(currentUser)) {
                redirectAttributes.addFlashAttribute("errorMessage", "You do not have permission to view this template");
                return "redirect:/templates";
            }
            
            model.addAttribute("template", template);
            model.addAttribute("canEdit", template.canBeEditedBy(currentUser));
            return "email-templates/preview";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/templates";
        }
    }

    /**
     * Gửi email test
     */
    @PostMapping("/{id}/send-test")
    public String sendTestEmail(@PathVariable Long id,
                               @RequestParam String testEmail,
                               RedirectAttributes redirectAttributes) {
        try {
            EmailTemplate template = templateService.getTemplateById(id);
            
            // Validate email format
            if (!emailSendingService.isValidEmailFormat(testEmail)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Invalid email address!");
                return "redirect:/templates/" + id;
            }

            boolean success = emailSendingService.sendPreviewEmail(testEmail, template);
            
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Test email has been sent to " + testEmail + " successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Unable to send test email. Please check email configuration.");
            }
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/templates/" + id;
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
}
