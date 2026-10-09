package org.example.demo.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.demo.dto.AppointmentDto;
import org.example.demo.model.Appointment;
import org.example.demo.model.Service;
import org.example.demo.model.User;
import org.example.demo.service.AppointmentService;
import org.example.demo.service.ServiceService;
import org.example.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/appointments")
@Tag(name = "Appointments API", description = "REST API для управления записями на стрижку")
public class AppointmentApiController {

    private final AppointmentService appointmentService;
    private final UserService userService;
    private final ServiceService serviceService;

    public AppointmentApiController(AppointmentService appointmentService,
                                    UserService userService,
                                    ServiceService serviceService) {
        this.appointmentService = appointmentService;
        this.userService = userService;
        this.serviceService = serviceService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех записей", description = "Поддерживает фильтрацию по статусу")
    public List<AppointmentDto> getAllAppointments(@RequestParam(required = false) String status) {
        List<Appointment> list;
        if (status != null && !status.isBlank()) {
            list = appointmentService.searchByStatus(status, org.springframework.data.domain.Pageable.unpaged()).getContent();
        } else {
            list = appointmentService.findAll();
        }
        return list.stream().map(AppointmentDto::fromEntity).collect(Collectors.toList());
    }

    private User resolveUser(org.springframework.security.core.Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        return userService.findByEmail(auth.getName());
    }

    @GetMapping("/my")
    @Operation(summary = "Получить записи текущего авторизованного пользователя")
    public List<AppointmentDto> getMyAppointments(org.springframework.security.core.Authentication auth) {
        User currentUser = resolveUser(auth);
        if (currentUser == null) {
            throw new IllegalArgumentException("Пользователь не аутентифицирован");
        }
        return appointmentService.findByClient(currentUser).stream()
                .map(AppointmentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить запись по ID")
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(AppointmentDto.fromEntity(appointment));
    }

    @PostMapping
    @Operation(summary = "Создать новую запись", description = "Проверяет доступность мастера и отсутствие наложения времени")
    public ResponseEntity<AppointmentDto> createAppointment(@Valid @RequestBody AppointmentDto.CreateRequest request,
                                                            org.springframework.security.core.Authentication auth) {
        User currentUser = resolveUser(auth);
        User client;
        if (request.getClientId() != null) {
            client = userService.findById(request.getClientId());
            if (client == null) {
                throw new IllegalArgumentException("Клиент с ID " + request.getClientId() + " не найден");
            }
        } else if (currentUser != null) {
            client = currentUser;
        } else {
            throw new IllegalArgumentException("Клиент должен быть указан или авторизован");
        }

        User master = userService.findById(request.getMasterId());
        if (master == null) {
            throw new IllegalArgumentException("Мастер с ID " + request.getMasterId() + " не найден");
        }

        Service service = serviceService.findById(request.getServiceId());
        if (service == null) {
            throw new IllegalArgumentException("Услуга с ID " + request.getServiceId() + " не найдена");
        }

        Appointment created = appointmentService.bookAppointment(client, master, service, request.getDateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(AppointmentDto.fromEntity(created));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Обновить статус записи")
    public ResponseEntity<AppointmentDto> updateStatus(@PathVariable Long id,
                                                       @Valid @RequestBody AppointmentDto.UpdateStatusRequest request) {
        Appointment updated = appointmentService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(AppointmentDto.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить или отменить запись")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentService.findById(id);
        if (appointment == null) {
            return ResponseEntity.notFound().build();
        }
        appointmentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
