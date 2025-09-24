package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TransferDto {

    @Schema(description = "Id перевода",
            example = "b0c66fe8-6a44-4bde-9d18-1f3c7f4036a4")
    private UUID id;

    @Schema(description = "Id карты-отправителя",
            example = "7c8e8aa8-a0ab-4dc9-a8a1-2f28ef0d2cf7")
    private UUID fromCardId;

    @Schema(description = "Id карты-получателя",
            example = "b8d3e66c-1c6a-4a65-85c0-1e5f6b8dc1aa")
    private UUID toCardId;

    @Schema(description = "Отображение маской карты-отправителя", example = "**** **** **** 1111")
    private String fromCardMasked;

    @Schema(description = "Отображение маской карты-получателя", example = "**** **** **** 0001")
    private String toCardMasked;

    @Schema(description = "Переведенная сумма", example = "150.75")
    private BigDecimal amount;

    @Schema(description = "Время создания перевода", example = "2025-09-19T18:55:00.628Z")
    private Instant createdAt;
}
