package org.example.demo.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.demo.dto.PortfolioDto;
import org.example.demo.model.Portfolio;
import org.example.demo.model.User;
import org.example.demo.service.PortfolioService;
import org.example.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/portfolios")
@Tag(name = "Portfolio API", description = "REST API для просмотра и управления портфолио специалистов")
public class PortfolioApiController {

    private final PortfolioService portfolioService;
    private final UserService userService;

    public PortfolioApiController(PortfolioService portfolioService, UserService userService) {
        this.portfolioService = portfolioService;
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Получить список работ портфолио")
    public List<PortfolioDto> getAllPortfolios() {
        return portfolioService.findAll().stream()
                .map(PortfolioDto::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить работу портфолио по ID")
    public ResponseEntity<PortfolioDto> getPortfolioById(@PathVariable Long id) {
        Portfolio portfolio = portfolioService.findById(id);
        if (portfolio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(PortfolioDto.fromEntity(portfolio));
    }

    @PostMapping
    @Operation(summary = "Добавить работу в портфолио")
    public ResponseEntity<PortfolioDto> createPortfolio(@Valid @RequestBody PortfolioDto.CreateRequest request) {
        User specialist = userService.findById(request.getSpecialistId());
        if (specialist == null) {
            throw new IllegalArgumentException("Специалист с ID " + request.getSpecialistId() + " не найден");
        }

        Portfolio portfolio = new Portfolio();
        portfolio.setImageUrl(request.getImageUrl());
        portfolio.setWorkDescription(request.getWorkDescription());
        portfolio.setSpecialist(specialist);

        Portfolio saved = portfolioService.save(portfolio);
        return ResponseEntity.status(HttpStatus.CREATED).body(PortfolioDto.fromEntity(saved));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить работу из портфолио")
    public ResponseEntity<Void> deletePortfolio(@PathVariable Long id) {
        Portfolio portfolio = portfolioService.findById(id);
        if (portfolio == null) {
            return ResponseEntity.notFound().build();
        }
        portfolioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
