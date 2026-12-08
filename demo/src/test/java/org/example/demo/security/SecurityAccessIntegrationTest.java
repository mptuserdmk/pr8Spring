package org.example.demo.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class SecurityAccessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private org.example.demo.repository.UserRepository userRepository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        if (!userRepository.existsByEmail("client@test.com")) {
            org.example.demo.model.User u = new org.example.demo.model.User();
            u.setEmail("client@test.com");
            u.setPassword("password");
            u.setRole(org.example.demo.model.Role.ROLE_USER);
            userRepository.save(u);
        }
    }

    @Test
    @DisplayName("Неавторизованный пользователь перенаправляется на /login при обращении к /booking")
    void unauthenticatedUser_RedirectedToLogin() throws Exception {
        mockMvc.perform(get("/booking"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("Пользователь с ролью USER имеет доступ к онлайн-записи /booking")
    void userRole_CanAccessBooking() throws Exception {
        mockMvc.perform(get("/booking").with(user("client@test.com").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Пользователь с ролью USER имеет доступ к личному кабинету /my-appointments")
    void userRole_CanAccessMyAppointments() throws Exception {
        mockMvc.perform(get("/my-appointments").with(user("client@test.com").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Пользователь с ролью USER перенаправляется на /access-denied при попытке зайти в /admin/users")
    void userRole_ForbiddenAdminArea() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("client@test.com").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @DisplayName("Администратор с ролью ADMIN имеет доступ к панели /admin/users")
    void adminRole_CanAccessAdminArea() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Каталог услуг API /api/v1/services доступен публично без авторизации")
    void publicAccess_ServicesApi() throws Exception {
        mockMvc.perform(get("/api/v1/services"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    @Test
    @DisplayName("GET /logout успешно завершает сессию и перенаправляет на /login?logout")
    void logoutGetRequest_RedirectsToLoginWithLogoutParam() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}
