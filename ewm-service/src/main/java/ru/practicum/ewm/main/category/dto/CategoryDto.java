package ru.practicum.ewm.main.category.dto;

import lombok.Builder;
import lombok.Data;
import ru.practicum.ewm.main.category.Category;

@Data
@Builder
public class CategoryDto {
    private long id;
    private String name;

    public static CategoryDto to(Category cat) {
        return CategoryDto.builder().id(cat.getId()).name(cat.getName()).build();
    }
}
