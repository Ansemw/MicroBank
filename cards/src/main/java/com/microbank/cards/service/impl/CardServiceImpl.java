package com.microbank.cards.service.impl;

import com.microbank.cards.dto.CardCreateRequestDto;
import com.microbank.cards.dto.CardDto;
import com.microbank.cards.dto.CardUpdateRequestDto;
import com.microbank.cards.entity.Card;
import com.microbank.cards.exception.AlreadyExistsException;
import com.microbank.cards.exception.InvalidRequestException;
import com.microbank.cards.exception.ResourceNotFoundException;
import com.microbank.cards.repository.CardRepository;
import com.microbank.cards.service.ICardService;
import com.microbank.cards.util.MappingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CardServiceImpl implements ICardService {

    private final CardRepository cardRepository;

    @Override
    @Transactional
    public CardDto createCard(CardCreateRequestDto cardCreateRequestDto) {

        if (cardRepository.findByMobileNumber(cardCreateRequestDto.mobileNumber()).isPresent())
            throw new AlreadyExistsException("Card with mobile number already exists");
        Card inputCard = MappingUtil.toCardEntity(cardCreateRequestDto);
        // random 16-digit number; the unique constraint on card_number guards against a collision
        long cardNumber = ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L, 10_000_000_000_000_000L);
        inputCard.setCardNumber(Long.toString(cardNumber));
        inputCard.setAmountUsed(BigDecimal.ZERO);
        inputCard.setAvailableAmount(inputCard.getTotalLimit());
        Card savedCard = cardRepository.save(inputCard);
        return MappingUtil.toCardDto(savedCard);
    }

    @Override
    public CardDto getCard(String mobileNumber) {
        return MappingUtil.toCardDto(findCard(mobileNumber));
    }

    @Override
    @Transactional
    public CardDto updateCard(CardUpdateRequestDto cardUpdateRequestDto, String mobileNumber) {

        Card existingCard = findCard(mobileNumber);
        if (cardUpdateRequestDto.amountUsed().compareTo(cardUpdateRequestDto.totalLimit()) > 0)
            throw new InvalidRequestException("Amount used cannot exceed total limit");
        existingCard.setCardType(cardUpdateRequestDto.cardType());
        existingCard.setTotalLimit(cardUpdateRequestDto.totalLimit());
        existingCard.setAmountUsed(cardUpdateRequestDto.amountUsed());
        existingCard.setAvailableAmount(existingCard.getAvailableAmount().subtract(cardUpdateRequestDto.amountUsed()));
        Card updatedCard = cardRepository.save(existingCard);
        return MappingUtil.toCardDto(updatedCard);
    }

    @Override
    @Transactional
    public void deleteCard(String mobileNumber) {
        cardRepository.delete(findCard(mobileNumber));
    }

    private Card findCard(String mobileNumber) {
        return cardRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("mobileNumber", mobileNumber));
    }
}
