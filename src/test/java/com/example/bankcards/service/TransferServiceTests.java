package com.example.bankcards.service;

import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.TransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.util.CardNumberEncryptor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

public class TransferServiceTests {
    private TransferService transferService;
    private CardRepository mockCardRepository;
    private TransferRepository mockTransferRepository;
    private TransferMapper transferMapper = Mappers.getMapper(TransferMapper.class);
    private CardNumberEncryptor mockEncryptor;

    private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID FROM_CARD_ID = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID TO_CARD_ID = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private User owner = User.builder().id(OWNER_ID).fullName("Owner").build();
    private BigDecimal amount = BigDecimal.valueOf(25);
    private TransferRequest request = TransferRequest.builder()
            .fromCardId(FROM_CARD_ID)
            .toCardId(TO_CARD_ID)
            .amount(amount)
            .build();
    private Card fromCard = Card.builder()
            .id(FROM_CARD_ID)
            .cardOwner(owner)
            .cardNumberEncrypted("enc-from")
            .cardNumberSuffix("0001")
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus(CardStatus.ACTIVE)
            .balance(new BigDecimal("100.00"))
            .build();
    private Card toCard = Card.builder()
            .id(TO_CARD_ID)
            .cardOwner(owner)
            .cardNumberEncrypted("enc-to")
            .cardNumberSuffix("0002")
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus(CardStatus.ACTIVE)
            .balance(new BigDecimal("50.00"))
            .build();

    @BeforeEach
    void setup() {
        mockCardRepository = mock(CardRepository.class);
        mockTransferRepository = mock(TransferRepository.class);
        mockEncryptor = mock(CardNumberEncryptor.class);
        transferService = new TransferService(mockCardRepository,
                mockTransferRepository,
                transferMapper,
                mockEncryptor);
    }

    @Test
    @DisplayName("Возвращает TransferDto транзакции")
    void transfer_Success() {
        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(amount)
                .createdAt(Instant.now())
                .build();

        TransferDto transferDto = transferMapper.toDto(transfer, mockEncryptor);

        Mockito.doReturn(Optional.of(fromCard)).when(mockCardRepository).findById(FROM_CARD_ID);
        Mockito.doReturn(Optional.of(toCard)).when(mockCardRepository).findById(TO_CARD_ID);
        Mockito.doReturn(transfer).when(mockTransferRepository).save(any(Transfer.class));

        var result = transferService.transfer(request);

        Mockito.verify(mockTransferRepository).save(any(Transfer.class));
        Assertions.assertThat(result).isEqualTo(transferDto);
        Assertions.assertThat(fromCard.getBalance()).isEqualByComparingTo("75");
        Assertions.assertThat(toCard.getBalance()).isEqualByComparingTo("75");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что переданы одинаковые карты")
    void transfer_SameCard() {
        request.setToCardId(FROM_CARD_ID);

        var exception = assertThrows(BadRequestException.class,
                () -> transferService.transfer(request));
        assertThat(exception.getMessage()).isEqualTo("Предоставлена одна и та же карта");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта отправителя не найдена")
    void transfer_FromCardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(FROM_CARD_ID);

        var exception = assertThrows(NotFoundException.class,
                () -> transferService.transfer(request));
        assertThat(exception.getMessage()).isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что на карте недостаточно средств")
    void transfer_InsufficientFunds() {

        fromCard.setBalance(BigDecimal.valueOf(0));
        Mockito.doReturn(Optional.of(fromCard)).when(mockCardRepository).findById(FROM_CARD_ID);

        var exception = assertThrows(BadRequestException.class,
                () -> transferService.transfer(request));
        assertThat(exception.getMessage()).isEqualTo("Недостаточно средств на карте");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта получателя не найдена")
    void transfer_ToCardNotFound() {

        Mockito.doReturn(Optional.of(fromCard)).when(mockCardRepository).findById(FROM_CARD_ID);
        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(TO_CARD_ID);

        var exception = assertThrows(NotFoundException.class,
                () -> transferService.transfer(request));
        assertThat(exception.getMessage()).isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что одна из карт неактивна")
    void transfer_InactiveCard() {

        fromCard.setCardStatus(CardStatus.BLOCKED);

        Mockito.doReturn(Optional.of(fromCard)).when(mockCardRepository).findById(FROM_CARD_ID);
        Mockito.doReturn(Optional.of(toCard)).when(mockCardRepository).findById(TO_CARD_ID);

        var exception = assertThrows(BadRequestException.class,
                () -> transferService.transfer(request));
        assertThat(exception.getMessage()).isEqualTo("Карты должны быть активны");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карты принадлежат разным людям")
    void transfer_DifferentOwners() {

        toCard.setCardOwner(User.builder().id(UUID.randomUUID()).build());

        Mockito.doReturn(Optional.of(fromCard)).when(mockCardRepository).findById(FROM_CARD_ID);
        Mockito.doReturn(Optional.of(toCard)).when(mockCardRepository).findById(TO_CARD_ID);

        var exception = assertThrows(ForbiddenException.class,
                () -> transferService.transfer(request));
        Assertions.assertThat(exception.getMessage()).isEqualTo("Карты должны иметь одного владельца");
    }
}
