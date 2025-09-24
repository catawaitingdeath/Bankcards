package com.example.bankcards.mapper;


import com.example.bankcards.dto.CardCreateDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.util.CardNumberEncryptor;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(componentModel = "spring", unmappedTargetPolicy = IGNORE)
public abstract class CardMapper {

    @Mapping(target = "maskedCardNumber", expression = "java(maskCard(card.getCardNumberEncrypted(), encryptor))")
    @Mapping(target = "ownerId", expression = "java(card.getCardOwner().getId())")
    public abstract CardDto toDto(Card card, CardNumberEncryptor encryptor);

    protected String maskCard(String encryptedNumber, CardNumberEncryptor encryptor) {
        String decrypted = encryptor.decrypt(encryptedNumber);
        return "**** **** **** " + decrypted.substring(decrypted.length() - 4);
    }

    public abstract Card toEntity(CardCreateDto cardCreateDto);

    public abstract void updateEntity(@MappingTarget Card entity, CardCreateDto dto);
}
