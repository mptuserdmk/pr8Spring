package org.example.demo.service;

import org.example.demo.model.Appointment;
import org.example.demo.model.Role;
import org.example.demo.model.User;
import org.example.demo.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository repository;

    @InjectMocks
    private AppointmentService appointmentService;

    private User client;
    private User master;
    private org.example.demo.model.Service haircutService;

    @BeforeEach
    void setUp() {
        client = new User();
        client.setId(1L);
        client.setEmail("client@example.com");
        client.setRole(Role.ROLE_USER);

        master = new User();
        master.setId(2L);
        master.setEmail("master@barbershop.com");
        master.setRole(Role.ROLE_MODERATOR);

        haircutService = new org.example.demo.model.Service();
        haircutService.setId(10L);
        haircutService.setName("Мужская стрижка Fade");
        haircutService.setPrice(BigDecimal.valueOf(1500));
        haircutService.setDuration(45);
    }

    @Test
    @DisplayName("Успешное бронирование услуги клиентом при свободном мастере")
    void bookAppointment_Success() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);

        when(repository.findByMasterAndDateTimeBetween(eq(master), any(), any()))
                .thenReturn(Collections.emptyList());

        when(repository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment appt = invocation.getArgument(0);
            appt.setId(100L);
            return appt;
        });

        Appointment created = appointmentService.bookAppointment(client, master, haircutService, futureTime);

        assertNotNull(created);
        assertEquals(100L, created.getId());
        assertEquals("PENDING", created.getStatus());
        assertEquals(client, created.getClient());
        assertEquals(master, created.getMaster());
        assertEquals(haircutService, created.getService());
        assertEquals(futureTime, created.getDateTime());
        verify(repository, times(1)).save(any(Appointment.class));
    }

    @Test
    @DisplayName("Ошибка бронирования при пересечении слотов времени у мастера")
    void bookAppointment_ConflictTime_ThrowsException() {
        LocalDateTime bookedTime = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);

        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(50L);
        existingAppointment.setMaster(master);
        existingAppointment.setService(haircutService);
        existingAppointment.setDateTime(bookedTime);
        existingAppointment.setStatus("CONFIRMED");

        when(repository.findByMasterAndDateTimeBetween(eq(master), any(), any()))
                .thenReturn(List.of(existingAppointment));

        // Попытка записаться на то же самое время
        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                appointmentService.bookAppointment(client, master, haircutService, bookedTime)
        );

        assertTrue(exception.getMessage().contains("уже занято"));
        verify(repository, never()).save(any(Appointment.class));
    }

    @Test
    @DisplayName("Ошибка бронирования на прошедшее время")
    void bookAppointment_PastTime_ThrowsException() {
        LocalDateTime pastTime = LocalDateTime.now().minusHours(2);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                appointmentService.bookAppointment(client, master, haircutService, pastTime)
        );

        assertTrue(exception.getMessage().contains("в будущем"));
        verify(repository, never()).save(any(Appointment.class));
    }

    @Test
    @DisplayName("Клиент успешно отменяет свою запись")
    void cancelByClient_Success() {
        Appointment appt = new Appointment();
        appt.setId(100L);
        appt.setClient(client);
        appt.setStatus("PENDING");

        when(repository.findById(100L)).thenReturn(Optional.of(appt));
        when(repository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appointment cancelled = appointmentService.cancelByClient(100L, client);

        assertEquals("CANCELLED", cancelled.getStatus());
        verify(repository, times(1)).save(appt);
    }

    @Test
    @DisplayName("Клиент не может отменить чужую запись")
    void cancelByClient_ForbiddenForOtherUser() {
        User anotherClient = new User();
        anotherClient.setId(99L);
        anotherClient.setEmail("stranger@example.com");

        Appointment appt = new Appointment();
        appt.setId(100L);
        appt.setClient(anotherClient);
        appt.setStatus("PENDING");

        when(repository.findById(100L)).thenReturn(Optional.of(appt));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                appointmentService.cancelByClient(100L, client)
        );

        assertTrue(exception.getMessage().contains("только свои записи"));
        verify(repository, never()).save(appt);
    }

    @Test
    @DisplayName("Обновление статуса записи")
    void updateStatus_Success() {
        Appointment appt = new Appointment();
        appt.setId(100L);
        appt.setStatus("PENDING");

        when(repository.findById(100L)).thenReturn(Optional.of(appt));
        when(repository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Appointment updated = appointmentService.updateStatus(100L, "COMPLETED");

        assertEquals("COMPLETED", updated.getStatus());
    }
}
