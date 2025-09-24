package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @Schema(description = "Id карты-отправителя",
            example = "7c8e8aa8-a0ab-4dc9-a8a1-2f28ef0d2cf7")
    @NotNull(message = "Поле не может быть пустым")
    private UUID fromCardId;

    @Schema(description = "Id карты-получателя",
            example = "b8d3e66c-1c6a-4a65-85c0-1e5f6b8dc1aa")
    @NotNull(message = "Поле не может быть пустым")
    private UUID toCardId;

    @Schema(description = "Сумма перевода", example = "150.75")
    @NotNull(message = "Поле не может быть пустым")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
    private BigDecimal amount;
}
