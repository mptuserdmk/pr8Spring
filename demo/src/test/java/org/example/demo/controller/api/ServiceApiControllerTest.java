package org.example.demo.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demo.dto.ServiceDto;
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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class ServiceApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @Test
    @DisplayName("GET /api/v1/services возвращает статус 200 OK и массив JSON")
    void getAllServices_ReturnsOkAndJson() throws Exception {
        mockMvc.perform(get("/api/v1/services"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("POST /api/v1/services создает услугу и возвращает 201 Created")
    void createService_ValidRequest_ReturnsCreated() throws Exception {
        ServiceDto.CreateOrUpdateRequest request = new ServiceDto.CreateOrUpdateRequest(
                "Моделирование бороды",
                "Премиальный уход за бородой",
                BigDecimal.valueOf(900),
                30,
                null
        );

        mockMvc.perform(post("/api/v1/services")
                        .with(user("admin@barbershop.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Моделирование бороды"))
                .andExpect(jsonPath("$.price").value(900))
                .andExpect(jsonPath("$.duration").value(30));
    }

    @Test
    @DisplayName("POST /api/v1/services с отрицательной ценой возвращает 400 Bad Request с описанием ошибки")
    void createService_NegativePrice_ReturnsBadRequest() throws Exception {
        ServiceDto.CreateOrUpdateRequest invalidRequest = new ServiceDto.CreateOrUpdateRequest(
                "Некорректная услуга",
                "Описание",
                BigDecimal.valueOf(-500),
                30,
                null
        );

        mockMvc.perform(post("/api/v1/services")
                        .with(user("admin@barbershop.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.price").isNotEmpty());
    }
}
