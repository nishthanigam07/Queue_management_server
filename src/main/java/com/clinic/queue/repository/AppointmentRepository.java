package com.clinic.queue.repository;

import com.clinic.queue.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    @Query("SELECT a FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL ORDER BY a.tokenNumber ASC")
    List<Appointment> findByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT COALESCE(MAX(a.tokenNumber), 0) FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL AND a.status != 'cancelled'")
    Integer findMaxTokenNumberByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    Optional<Appointment> findByIdAndArchivedAtIsNull(UUID id);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL")
    Integer countByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL AND a.status = 'waiting'")
    Integer countWaitingByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT COALESCE(MAX(a.tokenNumber), 0) FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL AND a.status = 'completed'")
    Integer findCurrentTokenByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentAt >= :start AND a.appointmentAt < :end AND a.archivedAt IS NULL AND a.status = 'waiting' ORDER BY a.tokenNumber ASC")
    List<Appointment> findWaitingByDate(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);
}
