package com.example.demo.monitor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMonitorRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @NotBlank(message = "URL is required")
        @Size(max = 500, message = "URL must be at most 500 characters")
        @Pattern(regexp = "(?i)^https?://\\S+$", message = "URL must start with http:// or https://")
        String url,

        @Min(value = 10, message = "Check interval must be at least 10 seconds")
        @Max(value = 3600, message = "Check interval must be at most 3600 seconds")
        int checkIntervalSeconds) {
}
