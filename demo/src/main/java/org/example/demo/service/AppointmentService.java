package org.example.demo.service;

import org.example.demo.model.Appointment;
import org.example.demo.model.User;
import org.example.demo.repository.AppointmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }

    public Page<Appointment> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Appointment> findAll() {
        return repository.findAll();
    }

    public Page<Appointment> searchByStatus(String status, Pageable pageable) {
        if (status == null || status.trim().isEmpty()) {
            return repository.findAll(pageable);
        }
        return repository.findByStatusContainingIgnoreCase(status.trim(), pageable);
    }

    public List<Appointment> findByClient(User client) {
        if (client == null) {
            return List.of();
        }
        return repository.findByClientOrderByDateTimeDesc(client);
    }

    public boolean isSlotAvailable(User master, LocalDateTime requestedTime, Integer durationMinutes, Long excludeId) {
        if (master == null || requestedTime == null) {
            return false;
        }
        int duration = (durationMinutes != null && durationMinutes > 0) ? durationMinutes : 45;
        LocalDateTime dayStart = requestedTime.toLocalDate().atStartOfDay();
        LocalDateTime dayEnd = requestedTime.toLocalDate().atTime(23, 59, 59);

        List<Appointment> masterAppointments = repository.findByMasterAndDateTimeBetween(master, dayStart, dayEnd);
        LocalDateTime requestedEnd = requestedTime.plusMinutes(duration);

        for (Appointment existing : masterAppointments) {
            if (excludeId != null && excludeId.equals(existing.getId())) {
                continue;
            }
            if ("CANCELLED".equalsIgnoreCase(existing.getStatus())) {
                continue;
            }
            int existingDuration = (existing.getService() != null && existing.getService().getDuration() != null)
                    ? existing.getService().getDuration()
                    : 45;
            LocalDateTime existingStart = existing.getDateTime();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingDuration);

            // Check if intervals [requestedTime, requestedEnd) and [existingStart, existingEnd) overlap
            if (requestedTime.isBefore(existingEnd) && existingStart.isBefore(requestedEnd)) {
                return false;
            }
        }
        return true;
    }

    public Appointment bookAppointment(User client, User master, org.example.demo.model.Service service, LocalDateTime dateTime) {
        if (client == null) {
            throw new IllegalArgumentException("Клиент не может быть пустым");
        }
        if (master == null) {
            throw new IllegalArgumentException("Мастер не выбран");
        }
        if (service == null) {
            throw new IllegalArgumentException("Услуга не выбрана");
        }
        if (dateTime == null || dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Время записи должно быть в будущем");
        }

        if (!isSlotAvailable(master, dateTime, service.getDuration(), null)) {
            throw new IllegalStateException("Выбранное время у мастера уже занято. Пожалуйста, выберите другое время.");
        }

        Appointment appointment = new Appointment();
        appointment.setClient(client);
        appointment.setMaster(master);
        appointment.setService(service);
        appointment.setDateTime(dateTime);
        appointment.setStatus("PENDING");

        return repository.save(appointment);
    }

    public Appointment cancelByClient(Long appointmentId, User client) {
        Appointment appointment = repository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Запись не найдена"));

        boolean isOwner = appointment.getClient() != null && client != null 
                && appointment.getClient().getId().equals(client.getId());
        
        if (!isOwner) {
            throw new IllegalStateException("Вы можете отменять только свои записи");
        }

        appointment.setStatus("CANCELLED");
        return repository.save(appointment);
    }

    public Appointment updateStatus(Long appointmentId, String newStatus) {
        Appointment appointment = repository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Запись не найдена"));

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Статус не может быть пустым");
        }
        appointment.setStatus(newStatus.trim().toUpperCase());
        return repository.save(appointment);
    }

    public Appointment save(Appointment appointment) {
        if (appointment != null) {
            return repository.save(appointment);
        }
        throw new IllegalArgumentException("Appointment cannot be null");
    }
    
    public Appointment findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}

