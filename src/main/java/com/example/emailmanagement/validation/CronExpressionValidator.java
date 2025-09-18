package com.example.emailmanagement.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CronExpressionValidator implements ConstraintValidator<ValidCronExpression, String> {

    @Override
    public void initialize(ValidCronExpression constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        return isValidCronExpression(value);
    }
    
    /**
     * Validate cron expression - duplicated from CronExpressionService to avoid dependency injection issues
     */
    private boolean isValidCronExpression(String cronExpression) {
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
}
