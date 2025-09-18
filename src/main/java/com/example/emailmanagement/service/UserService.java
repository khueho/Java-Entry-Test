package com.example.emailmanagement.service;

import com.example.emailmanagement.entity.User;
import com.example.emailmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }
        
        User foundUser = user.get();
        if (!foundUser.isCompanyEmail()) {
            throw new UsernameNotFoundException("Email is not a company email: " + email);
        }
        
        return foundUser;
    }

    /**
     * Đăng ký người dùng mới
     */
    public User registerUser(String name, String email, String password) {
        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists in the system");
        }

        // Kiểm tra email công ty
        User tempUser = new User();
        tempUser.setEmail(email);
        if (!tempUser.isCompanyEmail()) {
            throw new RuntimeException("Only company email registration allowed (@company.com or @yourcompany.com)");
        }

        // Tạo user mới với password đã mã hóa
        User user = new User(name, email, passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    /**
     * Tìm user theo email
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Kiểm tra user có thể gửi email không
     */
    public boolean canSendEmail(String email) {
        Optional<User> user = userRepository.findActiveUserByEmail(email);
        return user.isPresent() && user.get().isCompanyEmail();
    }

    /**
     * Thay đổi mật khẩu
     */
    public void changePassword(String email, String newPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    /**
     * Kiểm tra mật khẩu
     */
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * Mã hóa mật khẩu
     */
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}
