package com.clinic.queue.controller;

import com.clinic.queue.dto.WalkInRequest;
import com.clinic.queue.entity.Appointment;
import com.clinic.queue.repository.AppointmentRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {

    private final AppointmentRepository appointmentRepository;

    @PostMapping("/walk-in")
    public ResponseEntity<Appointment> walkIn(@Valid @RequestBody WalkInRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        LocalDate today = now.toLocalDate();
        OffsetDateTime dayStart = today.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime dayEnd = dayStart.plusDays(1);

        Integer maxToken = appointmentRepository.findMaxTokenNumberByDate(dayStart, dayEnd);
        int nextToken = maxToken + 1;

        Appointment appointment = Appointment.builder()
                .patientName(request.getPatientName())
                .appointmentAt(now)
                .tokenNumber(nextToken)
                .status("waiting")
                .createdAt(now)
                .updatedAt(now)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PatchMapping("/appointments/{id}/complete")
    public ResponseEntity<Appointment> completeAppointment(@PathVariable UUID id) {
        Appointment appointment = appointmentRepository.findByIdAndArchivedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        appointment.setStatus("completed");
        appointment.setUpdatedAt(OffsetDateTime.now());

        Appointment updated = appointmentRepository.save(appointment);
        return ResponseEntity.ok(updated);
    }
}
