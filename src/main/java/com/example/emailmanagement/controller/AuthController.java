package com.example.emailmanagement.controller;

import com.example.emailmanagement.entity.User;
import com.example.emailmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * Hiển thị trang đăng nhập
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {
        
        if (error != null) {
            model.addAttribute("error", "Incorrect email or password, or email is not a company email!");
        }
        
        if (logout != null) {
            model.addAttribute("message", "Logged out successfully!");
        }
        
        return "auth/login";
    }

    /**
     * Hiển thị trang đăng ký
     */
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    /**
     * Xử lý đăng ký người dùng
     */
    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("user") User user,
                                    BindingResult bindingResult,
                                    @RequestParam("confirmPassword") String confirmPassword,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        
        // Kiểm tra validation errors
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        // Kiểm tra mật khẩu xác nhận
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("passwordError", "Confirmation password does not match");
            return "auth/register";
        }

        try {
            // Đăng ký user
            userService.registerUser(user.getName(), user.getEmail(), user.getPassword());
            redirectAttributes.addFlashAttribute("success", 
                "Registration successful! You can login with your company email.");
            return "redirect:/login";
            
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    /**
     * Trang thông tin người dùng
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("user", user);
        }
        return "auth/profile";
    }

    /**
     * Thay đổi mật khẩu
     */
    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                               @RequestParam("newPassword") String newPassword,
                               @RequestParam("confirmPassword") String confirmPassword,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User)) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();

        // Kiểm tra mật khẩu hiện tại
        if (!userService.checkPassword(currentPassword, user.getPassword())) {
            model.addAttribute("error", "Current password is incorrect");
            model.addAttribute("user", user);
            return "auth/profile";
        }

        // Kiểm tra mật khẩu xác nhận
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Confirmation password does not match");
            model.addAttribute("user", user);
            return "auth/profile";
        }

        // Kiểm tra độ dài mật khẩu
        if (newPassword.length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters");
            model.addAttribute("user", user);
            return "auth/profile";
        }

        try {
            userService.changePassword(user.getEmail(), newPassword);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("error", "An error occurred while changing password");
            model.addAttribute("user", user);
            return "auth/profile";
        }
    }
}
