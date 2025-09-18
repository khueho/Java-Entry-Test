package com.example.emailmanagement.controller;

import com.example.emailmanagement.entity.EmailSchedule;
import com.example.emailmanagement.entity.EmailTemplate;
import com.example.emailmanagement.service.EmailScheduleService;
import com.example.emailmanagement.service.EmailTemplateService;
import com.example.emailmanagement.service.CronExpressionService;
import com.example.emailmanagement.service.EmailSendingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/schedules")
public class EmailScheduleController {

    private final EmailScheduleService scheduleService;
    private final EmailTemplateService templateService;
    private final CronExpressionService cronExpressionService;
    private final EmailSendingService emailSendingService;

    @Autowired
    public EmailScheduleController(EmailScheduleService scheduleService,
                                 EmailTemplateService templateService,
                                 CronExpressionService cronExpressionService,
                                 EmailSendingService emailSendingService) {
        this.scheduleService = scheduleService;
        this.templateService = templateService;
        this.cronExpressionService = cronExpressionService;
        this.emailSendingService = emailSendingService;
    }

    /**
     * Hiển thị danh sách schedule với phân trang và tìm kiếm
     */
    @GetMapping
    public String listSchedules(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "id") String sortBy,
                               @RequestParam(defaultValue = "desc") String sortDir,
                               @RequestParam(required = false) String search,
                               Model model) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EmailSchedule> schedulesPage = scheduleService.searchSchedulesForCurrentUser(search, pageable);

        model.addAttribute("schedulesPage", schedulesPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", schedulesPage.getTotalPages());
        model.addAttribute("totalElements", schedulesPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("cronExpressionService", cronExpressionService);
        model.addAttribute("pageTitle", "Email Schedules");

        return "schedules/list";
    }

    /**
     * Hiển thị form tạo schedule mới
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<EmailTemplate> availableTemplates = templateService.getAllTemplates();
        
        if (availableTemplates.isEmpty()) {
            model.addAttribute("errorMessage", "Please create at least one template before creating a schedule.");
            return "redirect:/templates/new";
        }

        EmailSchedule schedule = new EmailSchedule();
        schedule.setType(EmailSchedule.Type.DAILY); // Default type

        model.addAttribute("schedule", schedule);
        model.addAttribute("availableTemplates", availableTemplates);
        model.addAttribute("types", EmailSchedule.Type.values());
        model.addAttribute("pageTitle", "Create New Schedule");
        model.addAttribute("cronExpressionService", cronExpressionService);
        
        return "schedules/form";
    }

    /**
     * Xử lý tạo schedule mới
     */
    @PostMapping("/new")
    public String createSchedule(@Valid @ModelAttribute("schedule") EmailSchedule schedule,
                                BindingResult result,
                                @RequestParam(required = false) String customCron,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        
        // Email validation is already handled by @Email annotation

        // Use custom cron if provided
        if (customCron != null && !customCron.trim().isEmpty()) {
            schedule.setCronExpression(customCron.trim());
        }

        if (result.hasErrors()) {
            model.addAttribute("availableTemplates", templateService.getAllTemplates());
            model.addAttribute("types", EmailSchedule.Type.values());
            model.addAttribute("pageTitle", "Create New Schedule");
            model.addAttribute("cronExpressionService", cronExpressionService);
            return "schedules/form";
        }

        try {
            scheduleService.createSchedule(schedule);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Schedule has been created successfully!");
            return "redirect:/schedules";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("availableTemplates", templateService.getAllTemplates());
            model.addAttribute("types", EmailSchedule.Type.values());
            model.addAttribute("pageTitle", "Create New Schedule");
            model.addAttribute("cronExpressionService", cronExpressionService);
            return "schedules/form";
        }
    }

    /**
     * Hiển thị chi tiết schedule
     */
    @GetMapping("/{id}")
    public String viewSchedule(@PathVariable Long id, Model model) {
        try {
            EmailSchedule schedule = scheduleService.getScheduleByIdForCurrentUser(id);
            model.addAttribute("schedule", schedule);
            model.addAttribute("cronExpressionService", cronExpressionService);
            model.addAttribute("cronDescription", 
                cronExpressionService.describeCronExpression(schedule.getCronExpression()));
            model.addAttribute("pageTitle", "Schedule Details");
            return "schedules/detail";
        } catch (IllegalArgumentException | SecurityException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/schedules";
        }
    }

    /**
     * Hiển thị form chỉnh sửa schedule
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            EmailSchedule schedule = scheduleService.getScheduleByIdForCurrentUser(id);
            List<EmailTemplate> availableTemplates = templateService.getAllTemplates();

            model.addAttribute("schedule", schedule);
            model.addAttribute("availableTemplates", availableTemplates);
            model.addAttribute("types", EmailSchedule.Type.values());
            model.addAttribute("pageTitle", "Edit Schedule");
            model.addAttribute("cronExpressionService", cronExpressionService);
            
            return "schedules/form";
        } catch (IllegalArgumentException | SecurityException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/schedules";
        }
    }

    /**
     * Xử lý cập nhật schedule
     */
    @PostMapping("/{id}/edit")
    public String updateSchedule(@PathVariable Long id,
                                @Valid @ModelAttribute("schedule") EmailSchedule schedule,
                                BindingResult result,
                                @RequestParam(required = false) String customCron,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        
        // Email validation is already handled by @Email annotation

        // Use custom cron if provided
        if (customCron != null && !customCron.trim().isEmpty()) {
            schedule.setCronExpression(customCron.trim());
        }

        if (result.hasErrors()) {
            model.addAttribute("availableTemplates", templateService.getAllTemplates());
            model.addAttribute("types", EmailSchedule.Type.values());
            model.addAttribute("pageTitle", "Edit Schedule");
            model.addAttribute("cronExpressionService", cronExpressionService);
            return "schedules/form";
        }

        try {
            scheduleService.updateSchedule(id, schedule);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Schedule has been updated successfully!");
            return "redirect:/schedules/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("availableTemplates", templateService.getAllTemplates());
            model.addAttribute("types", EmailSchedule.Type.values());
            model.addAttribute("pageTitle", "Edit Schedule");
            model.addAttribute("cronExpressionService", cronExpressionService);
            return "schedules/form";
        }
    }

    /**
     * Xóa schedule
     */
    @PostMapping("/{id}/delete")
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleService.deleteSchedule(id);
            redirectAttributes.addFlashAttribute("successMessage", "Schedule has been deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/schedules";
    }

    /**
     * Kích hoạt/vô hiệu hóa schedule
     */
    @PostMapping("/{id}/toggle")
    public String toggleSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleService.toggleScheduleStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Schedule status has been updated!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/schedules/" + id;
    }

    /**
     * Kích hoạt schedule
     */
    @PostMapping("/{id}/activate")
    public String activateSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleService.activateSchedule(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Schedule has been activated!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/schedules/" + id;
    }

    /**
     * Vô hiệu hóa schedule
     */
    @PostMapping("/{id}/deactivate")
    public String deactivateSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleService.deactivateSchedule(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Schedule has been deactivated!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/schedules/" + id;
    }

    /**
     * Test gửi email ngay lập tức
     */
    @PostMapping("/{id}/send-now")
    public String sendNow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            EmailSchedule schedule = scheduleService.getScheduleByIdForCurrentUser(id);
            boolean success = emailSendingService.sendScheduledEmail(schedule);
            
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage", 
                    "✅ Email has been sent successfully to " + schedule.getReceiverEmail() + "!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "❌ Unable to send email. Please check email configuration.");
            }
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ An unexpected error occurred: " + e.getMessage());
        }
        
        return "redirect:/schedules/" + id;
    }

    /**
     * AJAX endpoint cho gửi email ngay lập tức
     */
    @PostMapping("/{id}/send-now-ajax")
    @ResponseBody
    public String sendNowAjax(@PathVariable Long id) {
        try {
            EmailSchedule schedule = scheduleService.getScheduleByIdForCurrentUser(id);
            boolean success = emailSendingService.sendScheduledEmail(schedule);
            
            if (success) {
                return "{\"success\": true, \"message\": \"✅ Email has been sent successfully to " + 
                       schedule.getReceiverEmail() + "!\"}";
            } else {
                return "{\"success\": false, \"message\": \"❌ Unable to send email. Please check email configuration.\"}";
            }
            
        } catch (IllegalArgumentException e) {
            return "{\"success\": false, \"message\": \"❌ " + e.getMessage().replace("\"", "\\\"") + "\"}";
        } catch (Exception e) {
            return "{\"success\": false, \"message\": \"❌ An unexpected error occurred: " + 
                   e.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }

    /**
     * Validate cron expression via AJAX
     */
    @PostMapping("/validate-cron")
    @ResponseBody
    public String validateCronExpression(@RequestParam String cronExpression) {
        boolean isValid = cronExpressionService.isValidCronExpression(cronExpression);
        if (isValid) {
            String description = cronExpressionService.describeCronExpression(cronExpression);
            return "{\"valid\": true, \"description\": \"" + description + "\"}";
        } else {
            return "{\"valid\": false, \"description\": \"Invalid cron expression\"}";
        }
    }

    /**
     * Generate cron expression for type
     */
    @PostMapping("/generate-cron")
    @ResponseBody
    public String generateCronExpression(@RequestParam String frequency) {
        try {
            EmailSchedule.Type type = EmailSchedule.Type.valueOf(frequency.toUpperCase());
            String cronExpression = cronExpressionService.generateCronExpression(type);
            String description = cronExpressionService.describeCronExpression(cronExpression);
            return "{\"cronExpression\": \"" + cronExpression + "\", \"description\": \"" + description + "\"}";
        } catch (Exception e) {
            return "{\"error\": \"Unable to create cron expression\"}";
        }
    }
}
