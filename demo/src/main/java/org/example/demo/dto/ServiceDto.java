package org.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import org.example.demo.model.Service;

public class ServiceDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer duration;
    private Long categoryId;
    private String categoryName;

    public ServiceDto() {}

    public ServiceDto(Long id, String name, String description, BigDecimal price, Integer duration, Long categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public static ServiceDto fromEntity(Service service) {
        if (service == null) return null;
        Long catId = service.getCategory() != null ? service.getCategory().getId() : null;
        String catName = service.getCategory() != null ? service.getCategory().getName() : null;
        return new ServiceDto(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getDuration(),
                catId,
                catName
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public static class CreateOrUpdateRequest {
        @NotBlank(message = "Название услуги не может быть пустым")
        private String name;

        private String description;

        @NotNull(message = "Укажите цену")
        @Positive(message = "Цена должна быть больше нуля")
        private BigDecimal price;

        @NotNull(message = "Укажите продолжительность")
        @Min(value = 15, message = "Продолжительность должна быть от 15 минут")
        private Integer duration;

        private Long categoryId;

        public CreateOrUpdateRequest() {}

        public CreateOrUpdateRequest(String name, String description, BigDecimal price, Integer duration, Long categoryId) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.duration = duration;
            this.categoryId = categoryId;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    }
}
