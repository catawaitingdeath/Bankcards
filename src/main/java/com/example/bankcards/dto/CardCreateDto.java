package com.example.bankcards.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardCreateDto {

    @Schema(description = "Id владельца карты", format = "uuid",
            example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    @NotNull(message = "Поле не может быть пустым")
    UUID ownerId;

    @Schema(description = "Номер карты из 16 знаков",
            example = "5555444433331111")
    @NotBlank(message = "Поле не может быть пустым")
    @Pattern(regexp = "^[0-9]{16}$", message = "Номер карты должен содержать 16 символов")
    String cardNumber;

    @Schema(description = "Срок действия карты", example = "2027-10-31")
    @NotNull(message = "Поле не может быть пустым")
    @Column(nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate expiryDate;

    @Schema(description = "Изначальный баланс на карте", example = "2500.00")
    @NotNull(message = "Поле не может быть пустым")
    @DecimalMin(value = "0.00", inclusive = true, message = "Баланс должен быть положительным")
    BigDecimal balance;
}
