package com.example.emailmanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "email_templates")
public class EmailTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Template name cannot be empty")
    @Size(max = 100, message = "Template name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Email subject cannot be empty")
    @Size(max = 200, message = "Email subject cannot exceed 200 characters")
    @Column(nullable = false, length = 200)
    private String subject;

    @NotBlank(message = "Email content cannot be empty")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    // User who created this template (null for system templates)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    // Flag to mark template as system template (available to all users)
    @Column(name = "is_system", nullable = false)
    private boolean isSystem = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EmailSchedule> schedules;

    // Constructors
    public EmailTemplate() {}

    public EmailTemplate(String name, String subject, String body) {
        this.name = name;
        this.subject = subject;
        this.body = body;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<EmailSchedule> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<EmailSchedule> schedules) {
        this.schedules = schedules;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public boolean isSystem() {
        return isSystem;
    }

    public void setSystem(boolean system) {
        isSystem = system;
    }

    // Helper method to check if template is in use
    public boolean isInUse() {
        return schedules != null && !schedules.isEmpty();
    }

    // Getter method for Thymeleaf template compatibility
    public boolean getInUse() {
        return isInUse();
    }

    // Helper method to check if current user can edit this template
    public boolean canBeEditedBy(User user) {
        if (isSystem) {
            return false; // System templates cannot be edited by users
        }
        if (user == null || createdBy == null) {
            return false;
        }
        // So sánh theo ID để tránh vấn đề với Hibernate lazy loading
        return user.getId() != null && user.getId().equals(createdBy.getId());
    }

    // Helper method to check if current user can view this template
    public boolean canBeViewedBy(User user) {
        if (isSystem) {
            return true; // System templates are visible to all users
        }
        if (user == null || createdBy == null) {
            return false;
        }
        // So sánh theo ID để tránh vấn đề với Hibernate lazy loading
        return user.getId() != null && user.getId().equals(createdBy.getId());
    }

    @Override
    public String toString() {
        return "EmailTemplate{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", subject='" + subject + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
