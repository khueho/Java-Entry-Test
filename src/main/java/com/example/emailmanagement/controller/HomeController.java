package com.example.emailmanagement.controller;

import com.example.emailmanagement.service.EmailScheduleService;
import com.example.emailmanagement.service.EmailSendingService;
import com.example.emailmanagement.service.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EmailTemplateService templateService;
    private final EmailScheduleService scheduleService;
    private final EmailSendingService emailSendingService;

    @Autowired
    public HomeController(EmailTemplateService templateService,
                         EmailScheduleService scheduleService,
                         EmailSendingService emailSendingService) {
        this.templateService = templateService;
        this.scheduleService = scheduleService;
        this.emailSendingService = emailSendingService;
    }

    /**
     * Trang chủ - Dashboard
     */
    @GetMapping("/")
    public String home(Model model) {
        // Lấy thống kê để hiển thị trên dashboard
        EmailTemplateService.TemplateStats templateStats = templateService.getTemplateStats();
        EmailScheduleService.ScheduleStats scheduleStats = scheduleService.getScheduleStatsForCurrentUser();
        EmailSendingService.EmailStats emailStats = emailSendingService.getEmailStats();

        model.addAttribute("templateStats", templateStats);
        model.addAttribute("scheduleStats", scheduleStats);
        model.addAttribute("emailStats", emailStats);

        // Lấy một số schedule gần đây của user hiện tại
        model.addAttribute("recentSchedules", scheduleService.getAllSchedulesForCurrentUser().stream().limit(5).toList());
        model.addAttribute("recentTemplates", templateService.getAllTemplates().stream().limit(5).toList());

        return "index";
    }

    /**
     * Trang dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        return home(model); // Redirect to home page for now
    }
}
