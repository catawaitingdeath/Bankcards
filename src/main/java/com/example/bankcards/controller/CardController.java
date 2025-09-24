package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.security.SecurityUtils;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Cards")
@SecurityRequirement(name = "bearerAuth")
public class CardController {
    private final CardService cardService;

    @PostMapping("/admin")
    @Operation(summary = "Создание новой карты")
    @ResponseStatus(HttpStatus.CREATED)
    public CardDto createCard(@RequestBody @Valid CardCreateDto createCard) {
        return cardService.create(createCard);
    }

    @GetMapping("/admin/{id}")
    @Operation(summary = "Получение данных о карте через id для админа")
    public CardDto getCard(
            @Parameter(in = ParameterIn.PATH, description = "Id карты", example = "187daa78-3a8f-4777-8e4b-a88bb00be25e")
            @PathVariable UUID id
    ) {
        return cardService.read(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получение данных о карте через id для пользователя")
    public CardDto getCardForOwner(
            @Parameter(in = ParameterIn.PATH, description = "Id карты", example = "187daa78-3a8f-4777-8e4b-a88bb00be25e")
            @PathVariable UUID id
    ) {
        SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BadRequestException("Необходима аутентификация"));
        return cardService.read(id);
    }

    @GetMapping("/admin")
    @Operation(summary = "Получение всех карт для администратора")
    public Page<CardDto> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return cardService.getAllCards(page, size);
    }

    @GetMapping
    @Operation(summary = "Получение всех карт для пользователя")
    public Page<CardDto> getAllCardsForOwner(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BadRequestException("Необходима аутентификация"));
        return cardService.getAllCardsForOwner(page, size, userId);
    }

    @PatchMapping("/admin/{id}")
    @Operation(summary = "Обновление данных о карте")
    public CardDto updateCard(
            @Parameter(in = ParameterIn.PATH, description = "Id карты")
            @PathVariable UUID id,
            @RequestBody @Valid CardCreateDto updatedCard
    ) {
        return cardService.update(id, updatedCard);
    }

    @DeleteMapping("/admin/{id}")
    @Operation(summary = "Удаление карты по id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCard(
            @Parameter(in = ParameterIn.PATH, description = "Id карты")
            @PathVariable UUID id
    ) {
        cardService.delete(id);
    }

    @PostMapping("/{id}/block")
    @Operation(summary = "Запрос блокировки карты")
    public void requestBlock(
            @Parameter(in = ParameterIn.PATH, description = "Id карты")
            @PathVariable UUID id
    ) {
        UUID userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BadRequestException("Необходима аутентификация"));
        cardService.requestBlock(id, userId);
    }

    @PostMapping("/admin/{id}")
    @Operation(summary = "Активация карты")
    public void activate(
            @Parameter(in = ParameterIn.PATH, description = "Id карты")
            @PathVariable UUID id
    ) {
        cardService.activate(id);
    }

    @PostMapping("/{id}/balance")
    @Operation(summary = "Просмотр баланса карты")
    public BigDecimal getBalance(
            @Parameter(in = ParameterIn.PATH, description = "Id карты")
            @PathVariable UUID id
    ) {
        SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BadRequestException("Необходима аутентификация"));
        return cardService.getBalance(id);
    }
}
