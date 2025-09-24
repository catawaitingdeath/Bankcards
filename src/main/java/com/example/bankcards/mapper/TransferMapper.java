package com.example.bankcards.mapper;

import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.util.CardNumberEncryptor;
import com.example.bankcards.util.MaskingUtils;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(componentModel = "spring", unmappedTargetPolicy = IGNORE)
public abstract class TransferMapper {

    @Mapping(target = "fromCardId", source = "fromCard.id")
    @Mapping(target = "toCardId", source = "toCard.id")
    @Mapping(target = "fromCardMasked", expression = "java(maskCard(transfer.getFromCard(), encryptor))")
    @Mapping(target = "toCardMasked", expression = "java(maskCard(transfer.getToCard(), encryptor))")
    public abstract TransferDto toDto(Transfer transfer, @Context CardNumberEncryptor encryptor);

    String maskCard(Card card, @Context CardNumberEncryptor encryptor) {
        return MaskingUtils.maskCardNumber(encryptor.decrypt(card.getCardNumberEncrypted()));
    }
}
