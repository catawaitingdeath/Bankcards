package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.AuthUser;
import com.example.bankcards.security.SecurityUtils;
import com.example.bankcards.util.CardNumberEncryptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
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
import java.util.Optional;

public class TransferControllerTests extends BasicControllerTests{

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CardNumberEncryptor cardNumberEncryptor;


    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void transferTest() throws Exception {
        User user = User.builder()
                .username("user")
                .password("password")
                .fullName("Иван Иванов")
                .enabled(true)
                .build();
        userRepository.save(user);
        Card fromCard = Card.builder()
                .cardOwner(user)
                .cardStatus(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(100))
                .cardNumberEncrypted(cardNumberEncryptor.encrypt("from-encrypted"))
                .cardNumberSuffix("1111")
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
        Card toCard = Card.builder()
                .cardOwner(user)
                .cardStatus(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(50))
                .cardNumberEncrypted(cardNumberEncryptor.encrypt("to-encrypted"))
                .cardNumberSuffix("2222")
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
        String requestJson = objectMapper.writeValueAsString(new TransferRequest(
                fromCard.getId(), toCard.getId(), BigDecimal.valueOf(25)
        ));

        try (MockedStatic<SecurityUtils> securityUtilsMocked = Mockito.mockStatic(SecurityUtils.class)) {
            securityUtilsMocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(Optional.of(user.getId()));

            mockMvc.perform(MockMvcRequestBuilders.post("/api/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(MockMvcResultMatchers.status().isCreated());
        }

        var transfers = transferRepository.findAll();
        Assertions.assertThat(transfers)
                .hasSize(1);
        Card updatedFromCard = cardRepository.findById(fromCard.getId()).orElseThrow();
        Card updatedToCard = cardRepository.findById(toCard.getId()).orElseThrow();
        Assertions.assertThat(updatedFromCard.getBalance()).isEqualByComparingTo("75");
        Assertions.assertThat(updatedToCard.getBalance()).isEqualByComparingTo("75");
    }
}
