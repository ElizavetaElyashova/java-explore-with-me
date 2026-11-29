package ru.practicum.ewm.main.event.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventAdminRequest {
    @Size(min = 20, max = 2000, message = "Длина должна быть от 20 до 2000 символов.")
    private String annotation;
    private Long category;
    @Size(min = 20, max = 7000, message = "Длина должна быть от 20 до 7000 символов.")
    private String description;
    private LocalDateTime eventDate;
    private Map<String, Float> location;
    private Boolean paid;
    @PositiveOrZero
    private Integer participantLimit;
    private Boolean requestModeration;
    private StateActionAdmin stateAction;
    @Size(min = 3, max = 120, message = "Длина должна быть от 3 до 120 символов.")
    private String title;

}
