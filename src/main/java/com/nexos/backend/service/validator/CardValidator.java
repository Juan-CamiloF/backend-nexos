package com.nexos.backend.service.validator;

import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.util.constants.Constants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;

@Component
public class CardValidator {

    public CardEntity validateCardExists(Optional<CardEntity> entity) {
        if (entity.isEmpty()) {
            throw new CardException(Constants.CARD_NOT_FOUND);
        }
        return entity.get();
    }

    public void validateActive(CardEntity card) {
        if (!card.isActive()) {
            throw new CardException(Constants.CARD_ALREADY_BLOCKED);
        }
    }

    public void validateNotBlocked(CardEntity card){
        if (!card.isActive()) {
            throw new CardException(Constants.CARD_BLOCKED_OPERATION);
        }
    }

    public void validateNotActive(CardEntity card) {
        if (card.isActive()) {
            throw new CardException(Constants.CARD_ALREADY_ACTIVE);
        }
    }

    public void validateNotExpired(CardEntity card) {
        YearMonth today = YearMonth.now();
        if (today.isAfter(card.getExpirationDate())) {
            throw new CardException(Constants.CARD_EXPIRED);
        }
    }

    public void validatePositiveAmount(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new CardException(Constants.AMOUNT_NEGATIVE);
        }
    }
}
