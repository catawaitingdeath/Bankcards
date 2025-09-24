package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDto {

    @Schema(description = "Уникальный логин",
            example = "BiggusDickus")
    @NotBlank(message = "Поле не может быть пустым")
    @Size(min = 3, max = 64, message = "Логин должен содержать от 3 до 64 символов")
    String username;

    @Schema(description = "Подходящий требованиям безопасности пароль",
            example = "MyStr0ngPassw0rd!")
    @NotBlank(message = "Поле не может быть пустым")
    @Size(min = 6, max = 128, message = "Пароль должен содержать от 6 до 128 символов")
    String password;

    @Schema(description = "Полное имя владельца аккаунта",
            example = "Иван Иванов")
    @NotBlank(message = "Поле не может быть пустым")
    @Pattern(regexp = "^[\\p{L}0-9 .'-]{2,128}$", message = "Полное имя содержит неподходящие символы")
    String fullName;
}
