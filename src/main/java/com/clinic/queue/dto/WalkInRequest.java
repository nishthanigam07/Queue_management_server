package com.clinic.queue.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WalkInRequest {

    @NotBlank(message = "Patient name is required")
    private String patientName;
}
