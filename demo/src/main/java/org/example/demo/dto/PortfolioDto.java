package org.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.demo.model.Portfolio;

public class PortfolioDto {
    private Long id;
    private String imageUrl;
    private String workDescription;
    private Long specialistId;
    private String specialistEmail;

    public PortfolioDto() {}

    public PortfolioDto(Long id, String imageUrl, String workDescription, Long specialistId, String specialistEmail) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.workDescription = workDescription;
        this.specialistId = specialistId;
        this.specialistEmail = specialistEmail;
    }

    public static PortfolioDto fromEntity(Portfolio portfolio) {
        if (portfolio == null) return null;
        Long specId = portfolio.getSpecialist() != null ? portfolio.getSpecialist().getId() : null;
        String specEmail = portfolio.getSpecialist() != null ? portfolio.getSpecialist().getEmail() : null;
        return new PortfolioDto(
                portfolio.getId(),
                portfolio.getImageUrl(),
                portfolio.getWorkDescription(),
                specId,
                specEmail
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getWorkDescription() { return workDescription; }
    public void setWorkDescription(String workDescription) { this.workDescription = workDescription; }
    public Long getSpecialistId() { return specialistId; }
    public void setSpecialistId(Long specialistId) { this.specialistId = specialistId; }
    public String getSpecialistEmail() { return specialistEmail; }
    public void setSpecialistEmail(String specialistEmail) { this.specialistEmail = specialistEmail; }

    public static class CreateRequest {
        @NotBlank(message = "URL изображения не может быть пустым")
        private String imageUrl;

        private String workDescription;

        @NotNull(message = "Укажите мастера/специалиста")
        private Long specialistId;

        public CreateRequest() {}

        public CreateRequest(String imageUrl, String workDescription, Long specialistId) {
            this.imageUrl = imageUrl;
            this.workDescription = workDescription;
            this.specialistId = specialistId;
        }

        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getWorkDescription() { return workDescription; }
        public void setWorkDescription(String workDescription) { this.workDescription = workDescription; }
        public Long getSpecialistId() { return specialistId; }
        public void setSpecialistId(Long specialistId) { this.specialistId = specialistId; }
    }
}
