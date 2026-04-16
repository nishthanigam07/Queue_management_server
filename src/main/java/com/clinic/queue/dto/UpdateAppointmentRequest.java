package com.clinic.queue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class UpdateAppointmentRequest {

    @NotBlank(message = "Patient name is required")
    private String patientName;

    @NotNull(message = "Appointment time is required")
    private OffsetDateTime appointmentAt;

    @NotBlank(message = "Status is required")
    private String status;
}
