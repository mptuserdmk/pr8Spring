package org.example.demo.repository;

import org.example.demo.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import org.example.demo.model.User;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Page<Appointment> findByStatusContainingIgnoreCase(String status, Pageable pageable);
    List<Appointment> findByClientOrderByDateTimeDesc(User client);
    List<Appointment> findByClientIdOrderByDateTimeDesc(Long clientId);
    List<Appointment> findByMasterAndDateTimeBetween(User master, LocalDateTime start, LocalDateTime end);
}
