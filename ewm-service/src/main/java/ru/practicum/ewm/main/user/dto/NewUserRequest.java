package ru.practicum.ewm.main.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NewUserRequest {
    @NotBlank
    @Size(min = 6, max = 254, message = "Длина от 6 до 254 символов.")
    @Email
    private String email;
    @NotBlank
    @Size(min = 2, max = 250, message = "Длина от 2 до 250 символов.")
    private String name;
}
