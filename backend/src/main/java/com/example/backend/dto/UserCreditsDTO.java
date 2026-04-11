package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserCreditsDTO {
    private String id;
    @NotBlank(message = "clerkId is required")
    private String clerkId;
    private Integer credits;
    @NotBlank(message = "plan is required")
    private String plan;
}
