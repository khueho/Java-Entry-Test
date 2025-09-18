package com.example.emailmanagement.service;

import com.example.emailmanagement.entity.EmailSchedule;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CronExpressionService {

    /**
     * Tạo cron expression dựa trên frequency
     */
    public String generateCronExpression(EmailSchedule.Type type) {
        switch (type) {
            case DAILY:
                return "0 0 9 * * ?"; // 9:00 AM every day
            case WEEKLY:
                return "0 0 9 ? * MON"; // 9:00 AM every Monday
            case MONTHLY:
                return "0 0 9 1 * ?"; // 9:00 AM on the 1st day of every month
            default:
                throw new IllegalArgumentException("Unsupported type: " + type);
        }
    }

    /**
     * Validate cron expression
     */
    public boolean isValidCronExpression(String cronExpression) {
        try {
            if (cronExpression == null || cronExpression.trim().isEmpty()) {
                return false;
            }

            String[] parts = cronExpression.trim().split("\\s+");
            
            // Cron expression should have 6 or 7 parts
            if (parts.length < 6 || parts.length > 7) {
                return false;
            }

            // Basic validation for each part
            return validateCronPart(parts[0], 0, 59, true) && // seconds
                   validateCronPart(parts[1], 0, 59, true) && // minutes
                   validateCronPart(parts[2], 0, 23, true) && // hours
                   validateCronPart(parts[3], 1, 31, true) && // day of month
                   validateCronPart(parts[4], 1, 12, true) && // month
                   validateCronPart(parts[5], 0, 7, true);    // day of week (0 = Sunday, 7 = Sunday)

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate individual cron part
     */
    private boolean validateCronPart(String part, int min, int max, boolean allowSpecialChars) {
        if (part == null || part.trim().isEmpty()) {
            return false;
        }

        part = part.trim();

        // Allow special characters
        if (allowSpecialChars && (part.equals("*") || part.equals("?"))) {
            return true;
        }

        // Handle ranges (e.g., 1-5)
        if (part.contains("-")) {
            String[] range = part.split("-");
            if (range.length == 2) {
                try {
                    int start = Integer.parseInt(range[0]);
                    int end = Integer.parseInt(range[1]);
                    return start >= min && start <= max && end >= min && end <= max && start <= end;
                } catch (NumberFormatException e) {
                    return false;
                }
            }
            return false;
        }

        // Handle lists (e.g., 1,3,5)
        if (part.contains(",")) {
            String[] values = part.split(",");
            for (String value : values) {
                if (!validateCronPart(value.trim(), min, max, false)) {
                    return false;
                }
            }
            return true;
        }

        // Handle step values (e.g., */5)
        if (part.contains("/")) {
            String[] stepParts = part.split("/");
            if (stepParts.length == 2) {
                try {
                    int step = Integer.parseInt(stepParts[1]);
                    return step > 0 && step <= max && 
                           (stepParts[0].equals("*") || validateCronPart(stepParts[0], min, max, false));
                } catch (NumberFormatException e) {
                    return false;
                }
            }
            return false;
        }

        // Handle single number
        try {
            int value = Integer.parseInt(part);
            return value >= min && value <= max;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Tính toán thời gian gửi tiếp theo dựa trên cron expression
     */
    public LocalDateTime calculateNextSendTime(String cronExpression, LocalDateTime fromTime) {
        if (!isValidCronExpression(cronExpression)) {
            throw new IllegalArgumentException("Invalid cron expression: " + cronExpression);
        }

        try {
            // Simple calculation for common cases
            String[] parts = cronExpression.trim().split("\\s+");
            int hour = Integer.parseInt(parts[2]);
            int minute = Integer.parseInt(parts[1]);
            int second = Integer.parseInt(parts[0]);

            LocalDateTime nextTime = fromTime.withHour(hour).withMinute(minute).withSecond(second).withNano(0);

            // QUAN TRỌNG: Luôn đảm bảo nextTime > fromTime để tránh gửi email liên tục
            // Nếu thời gian đã qua hoặc bằng thời gian hiện tại, chuyển sang lần gửi tiếp theo
            if (nextTime.isBefore(fromTime) || nextTime.equals(fromTime)) {
                if (parts[3].equals("*") && parts[4].equals("*") && parts[5].equals("?")) {
                    // Daily - add 1 day
                    nextTime = nextTime.plusDays(1);
                } else if (parts[3].equals("?") && parts[4].equals("*") && parts[5].equals("MON")) {
                    // Weekly - find next Monday
                    nextTime = findNextDayOfWeek(nextTime, 1); // Monday = 1
                } else if (parts[3].equals("1") && parts[4].equals("*") && parts[5].equals("?")) {
                    // Monthly - first day of next month
                    nextTime = nextTime.plusMonths(1).withDayOfMonth(1);
                } else {
                    // Generic case: add 1 day if current logic doesn't handle specific pattern
                    nextTime = nextTime.plusDays(1);
                }
            }

            // Double check: Đảm bảo nextTime luôn > fromTime (thêm ít nhất 1 phút)
            if (!nextTime.isAfter(fromTime)) {
                nextTime = fromTime.plusMinutes(1);
            }

            return nextTime;
        } catch (Exception e) {
            // Fallback: add 1 hour for any parsing error to ensure safe gap
            return fromTime.plusHours(1);
        }
    }

    /**
     * Tìm ngày tiếp theo trong tuần
     */
    private LocalDateTime findNextDayOfWeek(LocalDateTime fromTime, int targetDayOfWeek) {
        int currentDayOfWeek = fromTime.getDayOfWeek().getValue(); // Monday = 1, Sunday = 7
        int daysToAdd = (targetDayOfWeek - currentDayOfWeek + 7) % 7;
         
        // Nếu cùng ngày trong tuần, chuyển sang tuần tiếp theo
        if (daysToAdd == 0) {
            daysToAdd = 7; // Next week
        }
        
        LocalDateTime nextTime = fromTime.plusDays(daysToAdd);
        
        // Đảm bảo nextTime > fromTime (thêm ít nhất 1 phút nếu cần)
        if (!nextTime.isAfter(fromTime)) {
            nextTime = nextTime.plusDays(7); // Next occurrence of same day next week
        }
        
        return nextTime;
    }

    /**
     * Mô tả cron expression bằng tiếng Việt
     */
    public String describeCronExpression(String cronExpression) {
        if (!isValidCronExpression(cronExpression)) {
            return "Invalid cron expression";
        }

        try {
            String[] parts = cronExpression.trim().split("\\s+");
            int hour = Integer.parseInt(parts[2]);
            int minute = Integer.parseInt(parts[1]);

            String timeStr = String.format("%02d:%02d", hour, minute);

            if (parts[3].equals("*") && parts[4].equals("*") && parts[5].equals("?")) {
                return "Daily at " + timeStr;
            } else if (parts[3].equals("?") && parts[4].equals("*") && parts[5].equals("MON")) {
                return "Weekly on Monday at " + timeStr;
            } else if (parts[3].equals("1") && parts[4].equals("*") && parts[5].equals("?")) {
                return "Monthly on 1st at " + timeStr;
            } else {
                return "Custom schedule: " + cronExpression;
            }
        } catch (Exception e) {
            return "Cron expression: " + cronExpression;
        }
    }

    /**
     * Kiểm tra xem có phải cron expression cho daily không
     */
    public boolean isDailyCron(String cronExpression) {
        return cronExpression != null && cronExpression.matches("\\d+\\s+\\d+\\s+\\d+\\s+\\*\\s+\\*\\s+\\?");
    }

    /**
     * Kiểm tra xem có phải cron expression cho weekly không
     */
    public boolean isWeeklyCron(String cronExpression) {
        return cronExpression != null && cronExpression.matches("\\d+\\s+\\d+\\s+\\d+\\s+\\?\\s+\\*\\s+(MON|TUE|WED|THU|FRI|SAT|SUN)");
    }

    /**
     * Kiểm tra xem có phải cron expression cho monthly không
     */
    public boolean isMonthlyCron(String cronExpression) {
        return cronExpression != null && cronExpression.matches("\\d+\\s+\\d+\\s+\\d+\\s+\\d+\\s+\\*\\s+\\?");
    }
}
