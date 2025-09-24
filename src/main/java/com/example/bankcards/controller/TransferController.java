package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.security.SecurityUtils;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class TransferController {
    private final TransferService transferService;

    @PostMapping
    @Operation(summary = "Переводы между картами пользователя")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferDto createTransfer(@Valid @RequestBody TransferRequest request
    ) {
        SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BadRequestException("Необходима аутентификация"));

        return transferService.transfer(request);
    }
}
