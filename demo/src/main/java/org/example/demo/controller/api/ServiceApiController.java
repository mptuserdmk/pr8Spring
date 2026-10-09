package org.example.demo.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.demo.dto.ServiceDto;
import org.example.demo.model.Category;
import org.example.demo.model.Service;
import org.example.demo.service.CategoryService;
import org.example.demo.service.ServiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "Services API", description = "REST API для управления услугами барбершопа")
public class ServiceApiController {

    private final ServiceService serviceService;
    private final CategoryService categoryService;

    public ServiceApiController(ServiceService serviceService, CategoryService categoryService) {
        this.serviceService = serviceService;
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех услуг", description = "Возвращает все услуги или фильтрует по названию")
    public List<ServiceDto> getAllServices(@RequestParam(required = false) String search) {
        List<Service> list;
        if (search != null && !search.isBlank()) {
            list = serviceService.searchByName(search, org.springframework.data.domain.Pageable.unpaged()).getContent();
        } else {
            list = serviceService.findAll();
        }
        return list.stream().map(ServiceDto::fromEntity).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить услугу по ID")
    public ResponseEntity<ServiceDto> getServiceById(@PathVariable Long id) {
        Service service = serviceService.findById(id);
        if (service == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ServiceDto.fromEntity(service));
    }

    @PostMapping
    @Operation(summary = "Создать новую услугу")
    public ResponseEntity<ServiceDto> createService(@Valid @RequestBody ServiceDto.CreateOrUpdateRequest request) {
        Service service = new Service();
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());

        if (request.getCategoryId() != null) {
            Category category = categoryService.findById(request.getCategoryId());
            if (category == null) {
                throw new IllegalArgumentException("Категория с ID " + request.getCategoryId() + " не найдена");
            }
            service.setCategory(category);
        }

        Service saved = serviceService.save(service);
        return ResponseEntity.status(HttpStatus.CREATED).body(ServiceDto.fromEntity(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить существующую услугу")
    public ResponseEntity<ServiceDto> updateService(@PathVariable Long id,
                                                    @Valid @RequestBody ServiceDto.CreateOrUpdateRequest request) {
        Service service = serviceService.findById(id);
        if (service == null) {
            return ResponseEntity.notFound().build();
        }
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());

        if (request.getCategoryId() != null) {
            Category category = categoryService.findById(request.getCategoryId());
            if (category == null) {
                throw new IllegalArgumentException("Категория с ID " + request.getCategoryId() + " не найдена");
            }
            service.setCategory(category);
        } else {
            service.setCategory(null);
        }

        Service updated = serviceService.save(service);
        return ResponseEntity.ok(ServiceDto.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить услугу по ID")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        Service service = serviceService.findById(id);
        if (service == null) {
            return ResponseEntity.notFound().build();
        }
        serviceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
