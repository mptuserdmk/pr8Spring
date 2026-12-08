package org.example.demo.security;

import org.example.demo.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Настраиваем провайдер аутентификации
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        http.authenticationProvider(provider);

        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
            )
            .authorizeHttpRequests(auth -> auth
                // Публичный доступ
                .requestMatchers("/login", "/register", "/css/**", "/error", "/access-denied").permitAll()
                // Документация Swagger / OpenAPI
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                // Публичный просмотр каталога услуг и портфолио через API
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/services/**", "/api/v1/categories/**", "/api/v1/portfolios/**").permitAll()
                // Клиентская онлайн-запись и личный кабинет (доступно обычным пользователям)
                .requestMatchers("/booking", "/my-appointments", "/my-appointments/**").hasAnyRole("USER", "MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/appointments/my").hasAnyRole("USER", "MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/appointments").hasAnyRole("USER", "MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/users/me").hasAnyRole("USER", "MODERATOR", "ADMIN")
                // Только ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Модератор и Администратор — управление контентом и веб-панелями
                .requestMatchers(
                    "/services/add", "/services/edit/**", "/services/delete/**",
                    "/categories/add", "/categories/edit/**", "/categories/delete/**",
                    "/portfolios/add", "/portfolios/edit/**", "/portfolios/delete/**",
                    "/appointments", "/appointments/book", "/appointments/edit/**", "/appointments/delete/**",
                    "/users/**"
                ).hasAnyRole("MODERATOR", "ADMIN")
                // Изменение данных через API (кроме бронирования клиентом) - только модераторы и админы
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/**").hasAnyRole("MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/v1/**").hasAnyRole("MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.PATCH, "/api/v1/**").hasAnyRole("MODERATOR", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/v1/**").hasAnyRole("MODERATOR", "ADMIN")
                // Остальное — любой аутентифицированный
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/services", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(PathPatternRequestMatcher.pathPattern("/logout"))
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(handling -> handling
                .accessDeniedPage("/access-denied")
            );

        return http.build();
    }
}
