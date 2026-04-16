package com.clinic.queue.controller;

import com.clinic.queue.dto.CreateAppointmentRequest;
import com.clinic.queue.dto.UpdateAppointmentRequest;
import com.clinic.queue.entity.Appointment;
import com.clinic.queue.repository.AppointmentRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAppointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }

        OffsetDateTime start = date.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime end = start.plusDays(1);

        List<Appointment> appointments = appointmentRepository.findByDate(start, end);
        return ResponseEntity.ok(Map.of(
                "date", date.toString(),
                "count", appointments.size(),
                "appointments", appointments
        ));
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        LocalDate appointmentDate = request.getAppointmentAt().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
        OffsetDateTime dayStart = appointmentDate.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime dayEnd = dayStart.plusDays(1);

        Integer maxToken = appointmentRepository.findMaxTokenNumberByDate(dayStart, dayEnd);
        int nextToken = maxToken + 1;

        Appointment appointment = Appointment.builder()
                .patientName(request.getPatientName())
                .appointmentAt(request.getAppointmentAt())
                .tokenNumber(nextToken)
                .status("waiting")
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAppointmentRequest request) {

        Appointment appointment = appointmentRepository.findByIdAndArchivedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        String status = request.getStatus();
        if (!status.equals("waiting") && !status.equals("completed") && !status.equals("cancelled")) {
            throw new IllegalArgumentException("Status must be one of: waiting, completed, cancelled");
        }

        appointment.setPatientName(request.getPatientName());
        appointment.setAppointmentAt(request.getAppointmentAt());
        appointment.setStatus(status);
        appointment.setUpdatedAt(OffsetDateTime.now());

        Appointment updated = appointmentRepository.save(appointment);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAppointment(@PathVariable UUID id) {
        Appointment appointment = appointmentRepository.findByIdAndArchivedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        appointment.setArchivedAt(OffsetDateTime.now());
        appointment.setUpdatedAt(OffsetDateTime.now());
        appointmentRepository.save(appointment);

        return ResponseEntity.ok(Map.of("message", "Appointment deleted successfully"));
    }
}
