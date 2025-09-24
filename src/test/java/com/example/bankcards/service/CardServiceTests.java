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
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

public class CardServiceTests {
    private CardService cardService;
    private CardRepository mockCardRepository;
    private UserRepository mockUserRepository;
    private CardMapper cardMapper = Mappers.getMapper(CardMapper.class);
    private CardNumberEncryptor mockEncryptor;
    private final UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private CardCreateDto cardCreateDto1 = CardCreateDto.builder()
            .ownerId(UUID.fromString("d290f1ee-6c54-4b01-90e6-d701748f0851"))
            .cardNumber("5555444433331111")
            .expiryDate(LocalDate.now().plusYears(1))
            .balance(BigDecimal.valueOf(100000))
            .build();
    private CardCreateDto cardCreateDto2 = CardCreateDto.builder()
            .ownerId(UUID.fromString("6fbaf842-3265-4845-b10d-3e26b9e92d59"))
            .cardNumber("1111222233334444")
            .expiryDate(LocalDate.now().plusYears(1))
            .balance(BigDecimal.valueOf(100000))
            .build();
    private User user = User.builder()
            .id(UUID.fromString("d290f1ee-6c54-4b01-90e6-d701748f0851"))
            .fullName("Full Name")
            .username("username")
            .password("password")
            .enabled(true)
            .build();
    private Card cardEntity1 = Card.builder()
            .id(uuid)
            .cardNumberEncrypted("encrypted")
            .cardNumberSuffix("1111")
            .cardOwner(user)
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus(CardStatus.ACTIVE)
            .balance(BigDecimal.valueOf(100000))
            .build();
    private Card cardEntity2 = Card.builder()
            .id(UUID.fromString("6fbaf842-3265-4845-b10d-3e26b9e92d59"))
            .cardNumberEncrypted("encrypted1")
            .cardNumberSuffix("4444")
            .cardOwner(user)
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus(CardStatus.ACTIVE)
            .balance(BigDecimal.valueOf(100))
            .build();
    private CardDto cardDto1 = CardDto.builder()
            .id(uuid)
            .maskedCardNumber("**** **** **** 1111")
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus("ACTIVE")
            .balance(BigDecimal.valueOf(100000))
            .ownerId(user.getId())
            .build();
    private CardDto cardDto2 = CardDto.builder()
            .id(UUID.fromString("6fbaf842-3265-4845-b10d-3e26b9e92d59"))
            .maskedCardNumber("**** **** **** 4444")
            .expiryDate(LocalDate.now().plusYears(1))
            .cardStatus("ACTIVE")
            .balance(BigDecimal.valueOf(100))
            .ownerId(user.getId())
            .build();

    @BeforeEach
    void setup() {
        mockCardRepository = mock(CardRepository.class);
        mockUserRepository = mock(UserRepository.class);
        mockEncryptor = mock(CardNumberEncryptor.class);
        cardService = new CardService(cardMapper, mockCardRepository, mockUserRepository, mockEncryptor);
    }

    @Test
    @DisplayName("Возвращает получившийся CardDto")
    void create_Success() {

        Mockito.doReturn("encrypted").when(mockEncryptor).encrypt("5555444433331111");
        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn(false).when(mockCardRepository).existsByCardNumberEncrypted("encrypted");
        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findById(any());

        Mockito.doAnswer(invocation -> {
            var c = ((Card) invocation.getArgument(0));
            c.setId(uuid);
            return c;
        }).when(mockCardRepository).save(any());

        var actual = cardService.create(cardCreateDto1);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEqualTo(cardDto1);
    }

    @Test
    @DisplayName("Выбрасывает ошибку об отсутствии указанного владельца в репозитории")
    void create_WrongOwner() {

        var exception = assertThrows(NotFoundException.class, () -> cardService.create(cardCreateDto1));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Владелец не найден");
    }

    @Test
    @DisplayName("Выбрасывает ошибку о неверной дате истечения срока")
    void create_WrongExpiryDate() {

        var expiredCard = cardCreateDto1;
        expiredCard.setExpiryDate(LocalDate.now().minusYears(1));
        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findById(any());
        Mockito.doAnswer(invocation -> {
            var c = ((Card) invocation.getArgument(0));
            c.setId(uuid);
            return c;
        }).when(mockCardRepository).save(any());

        var exception = assertThrows(BadRequestException.class, () -> cardService.create(expiredCard));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Срок должен истекать в будущем");
    }

    @Test
    @DisplayName("Выбрасывает ошибку о том, что карта уже существует")
    void create_AlreadyExists() {

        Mockito.doReturn("encrypted").when(mockEncryptor).encrypt("5555444433331111");
        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn(true).when(mockCardRepository).existsByCardNumberEncrypted("encrypted");
        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findById(any());

        Mockito.doAnswer(invocation -> {
            var c = ((Card) invocation.getArgument(0));
            c.setId(uuid);
            return c;
        }).when(mockCardRepository).save(any());

        var exception = assertThrows(BadRequestException.class, () -> cardService.create(cardCreateDto1));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта уже зарегестрирована");
    }

    @Test
    @DisplayName("Возвращает CardDto с переданным id")
    void read_Success() {

        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn(Optional.of(cardEntity1)).when(mockCardRepository).findById(any());

        var actual = cardService.read(uuid);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEqualTo(cardDto1);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void read_CardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.read(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Возвращает обновленный CardDto с переданным id")
    void update_Success() {
        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn(Optional.of(cardEntity1)).when(mockCardRepository).findById(any());
        Mockito.doAnswer(invocation -> {
            var c = ((Card) invocation.getArgument(0));
            c.setId(uuid);
            return c;
        }).when(mockCardRepository).save(any());
        var updateCard = cardCreateDto1;
        updateCard.setBalance(BigDecimal.valueOf(10));
        var expectedCard = cardDto1;
        expectedCard.setBalance(BigDecimal.valueOf(10));

        var actual = cardService.update(uuid, updateCard);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEqualTo(cardDto1);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void update_CardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.read(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Показывает, что метод удаления карты был вызван")
    void delete_Success() {
        var cardEntity = new Card();
        cardEntity.setId(uuid);

        Mockito.doReturn(Optional.of(cardEntity)).when(mockCardRepository).findById(uuid);

        cardService.delete(uuid);
        Mockito.verify(mockCardRepository, Mockito.times(1)).delete(cardEntity);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void delete_CardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.delete(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Возвращает список всех карт в репозитории для пользователя")
    void getAllCardsForOwner_FullRepository() {
        List<CardDto> cardDtoList = new ArrayList<>();
        cardDtoList.add(cardDto1);
        cardDtoList.add(cardDto2);
        List<Card> cardEntityList = new ArrayList<>();
        cardEntityList.add(cardEntity1);
        cardEntityList.add(cardEntity2);

        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findById(any());
        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn("1111222233334444").when(mockEncryptor).decrypt("encrypted1");
        Mockito.doReturn(new PageImpl<>(cardEntityList))
                .when(mockCardRepository)
                .findAllByCardOwner(user, PageRequest.of(0, 10));

        var actual = cardService.getAllCardsForOwner(0, 10, uuid);
        Assertions.assertThat(actual.getContent())
                .isNotNull()
                .containsExactlyInAnyOrderElementsOf(cardDtoList);
    }

    @Test
    @DisplayName("Возвращает пустой список")
    void getAllCardsForOwner_EmptyRepository() {
        Page<Card> cardEntityList = Page.empty();

        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findById(uuid);
        Mockito.doReturn(cardEntityList).when(mockCardRepository).findAllByCardOwner(user, PageRequest.of(0, 10));

        var actual = cardService.getAllCardsForOwner(0, 10, uuid);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEmpty();
    }

    @Test
    @DisplayName("Возвращает список всех карт в репозитории")
    void getAllCards_FullRepository() {
        List<CardDto> cardDtoList = new ArrayList<>();
        cardDtoList.add(cardDto1);
        cardDtoList.add(cardDto2);
        List<Card> cardEntityList = new ArrayList<>();
        cardEntityList.add(cardEntity1);
        cardEntityList.add(cardEntity2);

        Mockito.doReturn("5555444433331111").when(mockEncryptor).decrypt("encrypted");
        Mockito.doReturn("1111222233334444").when(mockEncryptor).decrypt("encrypted1");
        Mockito.doReturn(new PageImpl<>(cardEntityList))
                .when(mockCardRepository)
                .findAll(PageRequest.of(0, 10));

        var actual = cardService.getAllCards(0, 10);
        Assertions.assertThat(actual.getContent())
                .isNotNull()
                .containsExactlyInAnyOrderElementsOf(cardDtoList);
    }

    @Test
    @DisplayName("Возвращает пустой список")
    void getAllCards_EmptyRepository() {
        List<Card> cardEntityList = List.of();

        Mockito.doReturn(cardEntityList).when(mockCardRepository).findAll();

        var actual = cardService.getAllCards(0, 10);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEmpty();
    }

    @Test
    @DisplayName("Изменяет статус карты на BLOCKED")
    void requestBlock_Success() {
        UUID userId = UUID.randomUUID();
        User owner = User.builder().id(userId).build();
        Card card = Card.builder()
                .id(uuid)
                .cardOwner(owner)
                .cardStatus(CardStatus.ACTIVE)
                .build();

        Mockito.doReturn(Optional.of(card)).when(mockCardRepository).findById(uuid);

        cardService.requestBlock(uuid, userId);
        Assertions.assertThat(card.getCardStatus())
                .isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void requestBlock_CardNotFound() {
        UUID userId = UUID.randomUUID();

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.requestBlock(uuid, userId));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта принадлежит другому пользователю")
    void requestBlock_Forbidden() {
        UUID userId = UUID.randomUUID();
        UUID anotherUserId = UUID.randomUUID();

        User owner = User.builder().id(anotherUserId).build();
        Card card = Card.builder()
                .id(uuid)
                .cardOwner(owner)
                .cardStatus(CardStatus.ACTIVE)
                .build();

        Mockito.doReturn(Optional.of(card)).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(ForbiddenException.class, () -> cardService.requestBlock(uuid, userId));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Вы можете блокировать только свои карты");
    }

    @Test
    @DisplayName("Изменяет статус карты на ACTIVE")
    void activate_Success() {
        UUID userId = UUID.randomUUID();
        User owner = User.builder().id(userId).build();
        Card card = Card.builder()
                .id(uuid)
                .cardOwner(owner)
                .cardStatus(CardStatus.BLOCKED)
                .build();

        Mockito.doReturn(Optional.of(card)).when(mockCardRepository).findById(uuid);

        cardService.activate(uuid);
        Assertions.assertThat(card.getCardStatus())
                .isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void activate_CardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.activate(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что у карты истек срок годности")
    void activate_ExpiredCard() {
        UUID cardId = UUID.randomUUID();
        Card expiredCard = Card.builder()
                .id(cardId)
                .cardStatus(CardStatus.EXPIRED)
                .build();

        Mockito.doReturn(Optional.of(expiredCard)).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(BadRequestException.class, () -> cardService.activate(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("У карты истек срок годности");
    }

    @Test
    @DisplayName("Выводит баланс карты с указанным id")
    void getBalance_Success() {
        var cardEntity = cardMapper.toEntity(cardCreateDto1);

        Mockito.doReturn(Optional.of(cardEntity)).when(mockCardRepository).findById(uuid);

        var balance = cardService.getBalance(uuid);
        Assertions.assertThat(balance)
                .isEqualTo(BigDecimal.valueOf(100000));
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что карта с указанным id не найдена")
    void getBalance_CardNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockCardRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> cardService.getBalance(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Карта не найдена");
    }
}
