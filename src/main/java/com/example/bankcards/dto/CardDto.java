package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {

    @Schema(description = "Id карты в формате UUID",
            example = "550e8400-e29b-41d4-a716-446655440000")
    @NotBlank(message = "Поле не может быть пустым")
    private UUID id;

    @Schema(description = "Зашифрованный номер карты",
            example = "**** **** **** 1234")
    @NotBlank(message = "Поле не может быть пустым")
    @Size(min = 19, max = 19, message = "Номер карты должен содержать 19 символов")
    private String maskedCardNumber;

    @Schema(description = "Срок действия карты",
            example = "11/23")
    @NotNull(message = "Поле не может быть пустым")
    private LocalDate expiryDate;

    @Schema(description = "Статус карты",
            example = "Заблокирована")
    @NotBlank(message = "Поле не может быть пустым")
    @Size(min = 7, message = "Статус карты должен содержать хотя бы 7 символов")
    private String cardStatus;

    @Schema(description = "Текущий баланс",
            example = "2500.00")
    private BigDecimal balance;

    @Schema(description = "Id владельца карты в формате UUID",
            example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID ownerId;
}
