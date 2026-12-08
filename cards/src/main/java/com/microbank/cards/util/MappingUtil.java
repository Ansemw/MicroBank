package com.microbank.cards.util;

import com.microbank.cards.dto.CardCreateRequestDto;
import com.microbank.cards.dto.CardDto;
import com.microbank.cards.entity.Card;

public final class MappingUtil {

    private MappingUtil() {
    }

    public static CardDto toCardDto(Card card) {
        if (card == null) {
            return null;
        }
        return new CardDto(
                card.getMobileNumber(),
                card.getCardNumber(),
                card.getCardType(),
                card.getTotalLimit(),
                card.getAmountUsed(),
                card.getAvailableAmount()
        );
    }

    // cardNumber, amountUsed and availableAmount are not client input, so the caller must set them
    public static Card toCardEntity(CardCreateRequestDto cardCreateRequestDto) {
        if (cardCreateRequestDto == null) {
            return null;
        }
        Card card = new Card();
        card.setMobileNumber(cardCreateRequestDto.mobileNumber());
        card.setCardType(cardCreateRequestDto.cardType());
        card.setTotalLimit(cardCreateRequestDto.totalLimit());
        return card;
    }
}
