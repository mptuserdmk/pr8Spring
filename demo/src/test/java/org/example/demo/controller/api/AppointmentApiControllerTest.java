package org.example.demo.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demo.dto.AppointmentDto;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class AppointmentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private User master;
    private User client;
    private Service service;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        serviceRepository.deleteAll();
        userRepository.deleteAll();

        client = new User();
        client.setEmail("client_api@test.com");
        client.setPassword("password123");
        client.setRole(Role.ROLE_USER);
        client = userRepository.save(client);

        master = new User();
        master.setEmail("master_api@test.com");
        master.setPassword("password123");
        master.setRole(Role.ROLE_MODERATOR);
        master = userRepository.save(master);

        service = new Service();
        service.setName("Стрижка ножницами");
        service.setPrice(BigDecimal.valueOf(1800));
        service.setDuration(45);
        service = serviceRepository.save(service);
    }

    @Test
    @DisplayName("GET /api/v1/appointments возвращает список записей")
    void getAllAppointments_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/appointments").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(master)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("POST /api/v1/appointments создает запись через REST API")
    void createAppointment_ReturnsCreated() throws Exception {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(2).withHour(15).withMinute(0).withSecond(0).withNano(0);

        AppointmentDto.CreateRequest request = new AppointmentDto.CreateRequest(
                futureTime,
                service.getId(),
                master.getId(),
                client.getId()
        );

        mockMvc.perform(post("/api/v1/appointments")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(client))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.serviceName").value("Стрижка ножницами"));
    }
}
