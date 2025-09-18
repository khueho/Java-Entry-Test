package com.example.emailmanagement.entity;

import com.example.emailmanagement.validation.ValidCronExpression;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "schedules")
public class EmailSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Template cannot be empty")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private EmailTemplate template;

    @NotBlank(message = "Schedule name cannot be empty")
    @Size(max = 100, message = "Schedule name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Schedule type cannot be empty")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @NotBlank(message = "Cron expression cannot be empty")
    @ValidCronExpression
    @Column(name = "cron_expression", nullable = false)
    private String cronExpression;

    @NotBlank(message = "Receiver email cannot be empty")
    @Email(message = "Invalid receiver email")
    @Size(max = 150, message = "Receiver email cannot exceed 150 characters")
    @Column(name = "receiver_email", nullable = false, length = 150)
    private String receiverEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_sent_at")
    private LocalDateTime lastSentAt;

    @Column(name = "next_send_at")
    private LocalDateTime nextSendAt;

    // Thông tin người tạo schedule
    @Column(name = "created_by_email", length = 150)
    private String createdByEmail;

    @Column(name = "created_by_name", length = 100)
    private String createdByName;

    // Enum for type
    public enum Type {
        DAILY("DAILY"),
        WEEKLY("WEEKLY"), 
        MONTHLY("MONTHLY"),
        CRON("CRON");

        private final String value;

        Type(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Type fromValue(String value) {
            for (Type type : Type.values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown type: " + value);
        }
    }

    // Enum for status
    public enum Status {
        ACTIVE("ACTIVE"),
        INACTIVE("INACTIVE");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status status : Status.values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown status: " + value);
        }
    }

    // Constructors
    public EmailSchedule() {}

    public EmailSchedule(EmailTemplate template, String name, Type type, String cronExpression, String receiverEmail) {
        this.template = template;
        this.name = name;
        this.type = type;
        this.cronExpression = cronExpression;
        this.receiverEmail = receiverEmail;
        this.status = Status.ACTIVE;
    }

    public EmailSchedule(EmailTemplate template, String name, Type type, String cronExpression, String receiverEmail, String createdByEmail, String createdByName) {
        this(template, name, type, cronExpression, receiverEmail);
        this.createdByEmail = createdByEmail;
        this.createdByName = createdByName;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EmailTemplate getTemplate() {
        return template;
    }

    public void setTemplate(EmailTemplate template) {
        this.template = template;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastSentAt() {
        return lastSentAt;
    }

    public void setLastSentAt(LocalDateTime lastSentAt) {
        this.lastSentAt = lastSentAt;
    }

    public LocalDateTime getNextSendAt() {
        return nextSendAt;
    }

    public void setNextSendAt(LocalDateTime nextSendAt) {
        this.nextSendAt = nextSendAt;
    }

    public String getCreatedByEmail() {
        return createdByEmail;
    }

    public void setCreatedByEmail(String createdByEmail) {
        this.createdByEmail = createdByEmail;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    // Helper methods
    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    @Override
    public String toString() {
        return "EmailSchedule{" +
                "id=" + id +
                ", templateId=" + (template != null ? template.getId() : null) +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", cronExpression='" + cronExpression + '\'' +
                ", receiverEmail='" + receiverEmail + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
