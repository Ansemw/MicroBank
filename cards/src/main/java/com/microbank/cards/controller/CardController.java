package com.microbank.cards.controller;

import com.microbank.cards.dto.CardCreateRequestDto;
import com.microbank.cards.dto.CardDto;
import com.microbank.cards.dto.CardUpdateRequestDto;
import com.microbank.cards.service.ICardService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/card")
@RequiredArgsConstructor
@Validated
public class CardController {

    private static final String MOBILE_REGEX = "[0-9]{10}";
    private static final String MOBILE_MESSAGE = "Mobile number must be 10 digits";

    private final ICardService cardService;

    @PostMapping
    public ResponseEntity<CardDto> createCard(@RequestBody @Valid CardCreateRequestDto cardCreateRequestDto) {
        CardDto savedCard = cardService.createCard(cardCreateRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCard);
    }

    @GetMapping
    public ResponseEntity<CardDto> getCard(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber) {
        return ResponseEntity.ok(cardService.getCard(mobileNumber));
    }

    @PutMapping
    public ResponseEntity<CardDto> updateCard(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber,
            @RequestBody @Valid CardUpdateRequestDto cardUpdateRequestDto) {
        return ResponseEntity.ok(cardService.updateCard(cardUpdateRequestDto, mobileNumber));
    }

    @DeleteMapping
    public ResponseEntity<String> deleteCard(
            @RequestParam @Pattern(regexp = MOBILE_REGEX, message = MOBILE_MESSAGE) String mobileNumber) {
        cardService.deleteCard(mobileNumber);
        return ResponseEntity.ok("Card deleted");
    }
}
