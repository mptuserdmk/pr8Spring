package org.example.demo.controller;

import org.example.demo.model.Appointment;
import org.example.demo.model.Role;
import org.example.demo.model.Service;
import org.example.demo.model.User;
import org.example.demo.repository.AppointmentRepository;
import org.example.demo.repository.ServiceRepository;
import org.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class ClientBookingMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private User client;
    private User master;
    private Service service;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        serviceRepository.deleteAll();
        userRepository.deleteAll();

        client = new User();
        client.setEmail("client_mvc@test.com");
        client.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi");
        client.setRole(Role.ROLE_USER);
        client = userRepository.save(client);

        master = new User();
        master.setEmail("master_mvc@test.com");
        master.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi");
        master.setRole(Role.ROLE_MODERATOR);
        master = userRepository.save(master);

        service = new Service();
        service.setName("Королевское бритье");
        service.setPrice(BigDecimal.valueOf(2000));
        service.setDuration(60);
        service = serviceRepository.save(service);
    }

    @Test
    @DisplayName("GET /booking отображает страницу формы записи")
    void getBookingPage_ReturnsOk() throws Exception {
        mockMvc.perform(get("/booking").with(user(client)))
                .andExpect(status().isOk())
                .andExpect(view().name("client/booking"))
                .andExpect(model().attributeExists("services"))
                .andExpect(model().attributeExists("masters"));
    }

    @Test
    @DisplayName("POST /booking успешно бронирует запись и перенаправляет в /my-appointments")
    void postBooking_Success_RedirectsToMyAppointments() throws Exception {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(3).withHour(12).withMinute(0).withSecond(0).withNano(0);

        mockMvc.perform(post("/booking")
                        .with(user(client))
                        .with(csrf())
                        .param("serviceId", service.getId().toString())
                        .param("masterId", master.getId().toString())
                        .param("dateTime", futureTime.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-appointments"))
                .andExpect(flash().attributeExists("success"));

        assertEquals(1, appointmentRepository.count());
    }

    @Test
    @DisplayName("GET /my-appointments отображает личный кабинет клиента")
    void getMyAppointmentsPage_ReturnsOk() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setClient(client);
        appointment.setMaster(master);
        appointment.setService(service);
        appointment.setDateTime(LocalDateTime.now().plusDays(1));
        appointment.setStatus("PENDING");
        appointmentRepository.save(appointment);

        mockMvc.perform(get("/my-appointments").with(user(client)))
                .andExpect(status().isOk())
                .andExpect(view().name("client/my-appointments"))
                .andExpect(model().attributeExists("appointments"));
    }

    @Test
    @DisplayName("POST /my-appointments/{id}/cancel отменяет запись клиента")
    void cancelAppointment_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setClient(client);
        appointment.setMaster(master);
        appointment.setService(service);
        appointment.setDateTime(LocalDateTime.now().plusDays(1));
        appointment.setStatus("PENDING");
        appointment = appointmentRepository.save(appointment);

        mockMvc.perform(post("/my-appointments/" + appointment.getId() + "/cancel")
                        .with(user(client))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-appointments"))
                .andExpect(flash().attributeExists("success"));

        Appointment updated = appointmentRepository.findById(appointment.getId()).orElseThrow();
        assertEquals("CANCELLED", updated.getStatus());
    }
}
