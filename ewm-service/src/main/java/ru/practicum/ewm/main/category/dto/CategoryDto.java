package ru.practicum.ewm.main.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import ru.practicum.ewm.main.category.Category;

@Data
@Builder
public class CategoryDto {
    private long id;
    @NotBlank
    @Size(min = 1, max = 50, message = "Длина должна быть от 1 до 50 символов.")
    private String name;

    public static CategoryDto to(Category cat) {
        return CategoryDto.builder().id(cat.getId()).name(cat.getName()).build();
    }
}
