package com.example.bankcards.mapper;

import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.util.CardNumberEncryptor;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-24T20:23:30+0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.7 (Microsoft)"
)
@Component
public class CardMapperImpl extends CardMapper {

    @Override
    public CardDto toDto(Card card, CardNumberEncryptor encryptor) {
        if ( card == null && encryptor == null ) {
            return null;
        }

        CardDto.CardDtoBuilder cardDto = CardDto.builder();

        if ( card != null ) {
            cardDto.id( card.getId() );
            cardDto.expiryDate( card.getExpiryDate() );
            if ( card.getCardStatus() != null ) {
                cardDto.cardStatus( card.getCardStatus().name() );
            }
            cardDto.balance( card.getBalance() );
        }
        cardDto.maskedCardNumber( maskCard(card.getCardNumberEncrypted(), encryptor) );
        cardDto.ownerId( card.getCardOwner().getId() );

        return cardDto.build();
    }

    @Override
    public Card toEntity(CardCreateDto cardCreateDto) {
        if ( cardCreateDto == null ) {
            return null;
        }

        Card.CardBuilder card = Card.builder();

        card.expiryDate( cardCreateDto.getExpiryDate() );
        card.balance( cardCreateDto.getBalance() );

        return card.build();
    }

    @Override
    public void updateEntity(Card entity, CardCreateDto dto) {
        if ( dto == null ) {
            return;
        }

        entity.setExpiryDate( dto.getExpiryDate() );
        entity.setBalance( dto.getBalance() );
    }
}
