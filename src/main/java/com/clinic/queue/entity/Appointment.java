package com.clinic.queue.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "token_number", nullable = false)
    private Integer tokenNumber;

    @Column(name = "patient_name", nullable = false)
    private String patientName;

    @Column(name = "appointment_at", nullable = false)
    private OffsetDateTime appointmentAt;

    @Column(nullable = false, columnDefinition = "appointment_status")
    @ColumnTransformer(write = "?::appointment_status")
    private String status;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "archived_at")
    private OffsetDateTime archivedAt;
}
