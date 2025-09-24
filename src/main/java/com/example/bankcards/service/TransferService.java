package com.example.bankcards.service;

import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.TransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.util.CardNumberEncryptor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final CardNumberEncryptor encryptor;

    @Transactional
    public TransferDto transfer(TransferRequest transferRequest) {
        var fromId = transferRequest.getFromCardId();
        var toId = transferRequest.getToCardId();
        var amount = transferRequest.getAmount();
        if (fromId.equals(toId)) {
            throw new BadRequestException("Предоставлена одна и та же карта");
        }
        var fromCard = cardRepository.findById(fromId)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Недостаточно средств на карте");
        }
        var toCard = cardRepository.findById(toId)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        if (fromCard.getCardStatus() != CardStatus.ACTIVE || toCard.getCardStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Карты должны быть активны");
        }
        if (!Objects.equals(fromCard.getCardOwner().getId(), toCard.getCardOwner().getId())) {
            throw new ForbiddenException("Карты должны иметь одного владельца");
        }
        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));
        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(amount)
                .createdAt(Instant.now())
                .build();
        Transfer saved = transferRepository.save(transfer);
        return transferMapper.toDto(saved, encryptor);
    }
}
