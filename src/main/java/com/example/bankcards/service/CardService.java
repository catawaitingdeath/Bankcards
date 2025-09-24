package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberEncryptor;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardMapper cardMapper;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberEncryptor encryptor;

    @Transactional
    public CardDto create(CardCreateDto createCard) {
        User owner = userRepository.findById(createCard.getOwnerId())
                .orElseThrow(() -> new NotFoundException("Владелец не найден"));
        if (createCard.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Срок должен истекать в будущем");
        }
        String encryptedNumber = encryptor.encrypt(createCard.getCardNumber());
        if (cardRepository.existsByCardNumberEncrypted(encryptedNumber)) {
            throw new BadRequestException("Карта уже зарегестрирована");
        }
        String cardNumber = createCard.getCardNumber();
        Card card = Card.builder()
                .cardOwner(owner)
                .cardNumberEncrypted(encryptedNumber)
                .cardNumberSuffix(cardNumber.substring(cardNumber.length() - 4))
                .expiryDate(createCard.getExpiryDate())
                .cardStatus(CardStatus.ACTIVE)
                .balance(createCard.getBalance())
                .build();
        Card saved = cardRepository.save(card);
        return cardMapper.toDto(saved, encryptor);
    }

    public CardDto read(UUID id) {
        var cardEntity = cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        return cardMapper.toDto(cardEntity, encryptor);
    }

    public CardDto update(UUID id, CardCreateDto updateCard) {
        var cardEntity = cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        cardMapper.updateEntity(cardEntity, updateCard);
        var result = cardRepository.save(cardEntity);
        return cardMapper.toDto(result, encryptor);
    }

    @Transactional
    public void delete(UUID id) {
        var cardEntity = cardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        cardRepository.delete(cardEntity);
    }

    public Page<CardDto> getAllCardsForOwner(Integer pageNumber, Integer pageSize, UUID ownerId) {
        var user = userRepository.findById(ownerId)
                .orElseThrow(() -> new BadRequestException("Пользователь не найден"));
        var result = new ArrayList<CardDto>();
        var cards = cardRepository.findAllByCardOwner(user, PageRequest.of(pageNumber, pageSize));
        if (cards == null) {
            return Page.empty();
        }
        cards.forEach(t -> result.add(cardMapper.toDto(t, encryptor)));
        return new PageImpl<>(result, cards.getPageable(), cards.getTotalElements());
    }

    public Page<CardDto> getAllCards(Integer pageNumber, Integer pageSize) {
        var result = new ArrayList<CardDto>();
        var cards = cardRepository.findAll(PageRequest.of(pageNumber, pageSize));
        if (cards == null) {
            return Page.empty();
        }
        cards.forEach(t -> result.add(cardMapper.toDto(t, encryptor)));
        return new PageImpl<>(result, cards.getPageable(), cards.getTotalElements());
    }

    @Transactional
    public void requestBlock(UUID cardId, UUID userId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        if (!Objects.equals(card.getCardOwner().getId(), userId)) {
            throw new ForbiddenException("Вы можете блокировать только свои карты");
        }
        card.setCardStatus(CardStatus.BLOCKED);
    }

    @Transactional
    public void activate(UUID cardId) {
        var cardEntity = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        if(cardEntity.getCardStatus().equals(CardStatus.EXPIRED)) {
           throw new BadRequestException("У карты истек срок годности");
        }
        cardEntity.setCardStatus(CardStatus.ACTIVE);
    }

    public BigDecimal getBalance(UUID cardId) {
        var cardEntity = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
        return cardEntity.getBalance();
    }

}
