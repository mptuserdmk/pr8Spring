package org.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import org.example.demo.model.Category;

public class CategoryDto {
    private Long id;
    private String name;
    private String description;

    public CategoryDto() {}

    public CategoryDto(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static CategoryDto fromEntity(Category category) {
        if (category == null) return null;
        return new CategoryDto(category.getId(), category.getName(), category.getDescription());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public static class CreateRequest {
        @NotBlank(message = "Название категории не может быть пустым")
        private String name;
        private String description;

        public CreateRequest() {}
        public CreateRequest(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
