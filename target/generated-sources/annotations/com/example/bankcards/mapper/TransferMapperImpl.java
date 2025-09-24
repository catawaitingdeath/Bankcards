package com.example.bankcards.mapper;

import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.util.CardNumberEncryptor;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-24T20:23:30+0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.7 (Microsoft)"
)
@Component
public class TransferMapperImpl extends TransferMapper {

    @Override
    public TransferDto toDto(Transfer transfer, CardNumberEncryptor encryptor) {
        if ( transfer == null ) {
            return null;
        }

        TransferDto.TransferDtoBuilder transferDto = TransferDto.builder();

        transferDto.fromCardId( transferFromCardId( transfer ) );
        transferDto.toCardId( transferToCardId( transfer ) );
        transferDto.id( transfer.getId() );
        transferDto.amount( transfer.getAmount() );
        transferDto.createdAt( transfer.getCreatedAt() );

        transferDto.fromCardMasked( maskCard(transfer.getFromCard(), encryptor) );
        transferDto.toCardMasked( maskCard(transfer.getToCard(), encryptor) );

        return transferDto.build();
    }

    private UUID transferFromCardId(Transfer transfer) {
        if ( transfer == null ) {
            return null;
        }
        Card fromCard = transfer.getFromCard();
        if ( fromCard == null ) {
            return null;
        }
        UUID id = fromCard.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID transferToCardId(Transfer transfer) {
        if ( transfer == null ) {
            return null;
        }
        Card toCard = transfer.getToCard();
        if ( toCard == null ) {
            return null;
        }
        UUID id = toCard.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
