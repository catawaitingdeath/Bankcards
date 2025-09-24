package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.AuthUser;
import com.example.bankcards.util.CardNumberEncryptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CardControllerTests extends BasicControllerTests{

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CardNumberEncryptor cardNumberEncryptor;

    private User user;
    private Card card1;
    private Card card2;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        user = User.builder()
                .username("user")
                .fullName("Иван Иванов")
                .password("password")
                .enabled(true)
                .build();
        userRepository.save(user);

        String encryptedNumber1 = cardNumberEncryptor.encrypt("1234123412341234");
        card1 = Card.builder()
                .cardOwner(user)
                .balance(BigDecimal.valueOf(200))
                .cardStatus(CardStatus.ACTIVE)
                .cardNumberSuffix("1234")
                .cardNumberEncrypted(encryptedNumber1)
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
        cardRepository.save(card1);

        String encryptedNumber2 = cardNumberEncryptor.encrypt("1111111111111111");
        card2 = Card.builder()
                .cardOwner(user)
                .balance(BigDecimal.valueOf(300))
                .cardStatus(CardStatus.ACTIVE)
                .cardNumberSuffix("1111")
                .cardNumberEncrypted(encryptedNumber2)
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
        cardRepository.save(card2);

        AuthUser authUser = AuthUser.fromUser(user);
        Authentication auth = new UsernamePasswordAuthenticationToken(authUser, null, authUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createCardTest() throws Exception {
        CardCreateDto dto = CardCreateDto.builder()
                .ownerId(user.getId())
                .cardNumber("1111222233334444")
                .expiryDate(LocalDate.now().plusYears(1))
                .balance(BigDecimal.valueOf(100))
                .build();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cards/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value(100))
                .andExpect(MockMvcResultMatchers.jsonPath("$.cardStatus").value("ACTIVE"));
    }

    @Test
    void getCardTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/cards/admin/{id}", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value(200));
    }

    @Test
    void getCardForOwnerTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/cards/{id}", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value(200));
    }

    @Test
    void getAllCardsTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/cards/admin")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(2));
    }

    @Test
    void getAllCardsForOwnerTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].cardStatus").value("ACTIVE"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[1].cardStatus").value("ACTIVE"));
    }

    @Test
    void updateCardTest() throws Exception {
        CardCreateDto updateDto = CardCreateDto.builder()
                .ownerId(user.getId())
                .cardNumber("5555666677778888")
                .expiryDate(LocalDate.now().plusYears(2))
                .balance(BigDecimal.valueOf(500))
                .build();

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/cards/admin/{id}", card1.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.balance").value(500));
    }

    @Test
    void deleteCardTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/cards/admin/{id}", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    void requestBlockTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/cards/{id}/block", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk());

        Card updatedCard = cardRepository.findById(card1.getId()).orElseThrow();
        Assertions.assertEquals(CardStatus.BLOCKED, updatedCard.getCardStatus());
    }

    @Test
    void activateCardTest() throws Exception {

        card1.setCardStatus(CardStatus.BLOCKED);
        cardRepository.save(card1);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cards/admin/{id}", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk());

        Card updatedCard = cardRepository.findById(card1.getId()).orElseThrow();
        Assertions.assertEquals(CardStatus.ACTIVE, updatedCard.getCardStatus());
    }

    @Test
    void getBalanceTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/cards/{id}/balance", card1.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("200.00"));
    }
}
