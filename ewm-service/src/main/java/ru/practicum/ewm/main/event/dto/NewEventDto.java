package ru.practicum.ewm.main.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class NewEventDto {
    @NotBlank
    @Size(min = 20, max = 2000, message = "Длина должна быть от 20 до 2000 символов.")
    private String annotation;
    @NotNull
    private Long category;
    @NotBlank
    @Size(min = 20, max = 7000, message = "Длина должна быть от 20 до 7000 символов.")
    private String description;
    @NotNull
    private String eventDate;
    @NotNull
    private Map<String, Float> location;
    private boolean paid;
    @PositiveOrZero
    private int participantLimit;
    private Boolean requestModeration;
    @NotBlank
    @Size(min = 3, max = 120, message = "Длина должна быть от 3 до 120 символов.")
    private String title;
}
