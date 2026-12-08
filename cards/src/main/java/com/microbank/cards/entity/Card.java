package com.microbank.cards.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Card extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long cardId;

    @Column(name = "mobile_number", unique = true)
    private String mobileNumber;

    @Column(name = "card_number", unique = true)
    private String cardNumber;

    @Column(name = "card_type")
    private String cardType;

    @Column(name = "total_limit", precision = 19, scale = 2)
    private BigDecimal totalLimit;

    @Column(name = "amount_used", precision = 19, scale = 2)
    private BigDecimal amountUsed;

    @Column(name = "available_amount", precision = 19, scale = 2)
    private BigDecimal availableAmount;

}
