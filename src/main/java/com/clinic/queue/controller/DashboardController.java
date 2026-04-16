package com.clinic.queue.controller;

import com.clinic.queue.entity.Appointment;
import com.clinic.queue.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AppointmentRepository appointmentRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }

        OffsetDateTime start = date.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime end = start.plusDays(1);

        Integer totalAppointments = appointmentRepository.countByDate(start, end);
        Integer waitingPatients = appointmentRepository.countWaitingByDate(start, end);
        Integer currentToken = appointmentRepository.findCurrentTokenByDate(start, end);
        List<Appointment> nextInLine = appointmentRepository.findWaitingByDate(start, end);

        return ResponseEntity.ok(Map.of(
                "totalAppointments", totalAppointments,
                "waitingPatients", waitingPatients,
                "currentToken", currentToken,
                "nextInLine", nextInLine
        ));
    }
}
