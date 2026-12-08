package com.microbank.cards.service;

import com.microbank.cards.dto.CardCreateRequestDto;
import com.microbank.cards.dto.CardDto;
import com.microbank.cards.dto.CardUpdateRequestDto;

public interface ICardService {

    CardDto createCard(CardCreateRequestDto cardCreateRequestDto);
    CardDto getCard(String mobileNumber);
    CardDto updateCard(CardUpdateRequestDto cardUpdateRequestDto, String mobileNumber);
    void deleteCard(String mobileNumber);
}
