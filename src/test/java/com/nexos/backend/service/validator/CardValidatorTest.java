package com.nexos.backend.service.validator;

import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.util.constants.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CardValidatorTest {

    private CardValidator cardValidator;

    @BeforeEach
    void setUp() {
        cardValidator = new CardValidator();
    }

    @Test
    void validateCardExists_success_returnsEntity() {
        CardEntity card = new CardEntity();
        Optional<CardEntity> optional = Optional.of(card);

        CardEntity result = cardValidator.validateCardExists(optional);

        assertNotNull(result);
        assertEquals(card, result);
    }

    @Test
    void validateCardExists_empty_throwsCardException() {
        Optional<CardEntity> optional = Optional.empty();

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validateCardExists(optional)
        );

        assertEquals(Constants.CARD_NOT_FOUND, exception.getMessage());
    }

    @Test
    void validateActive_activeCard_success() {
        CardEntity card = new CardEntity();
        card.setActive(true);

        assertDoesNotThrow(() -> cardValidator.validateActive(card));
    }

    @Test
    void validateActive_inactiveCard_throwsCardException() {
        CardEntity card = new CardEntity();
        card.setActive(false);

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validateActive(card)
        );

        assertEquals(Constants.CARD_ALREADY_BLOCKED, exception.getMessage());
    }

    @Test
    void validateNotBlocked_activeCard_success() {
        CardEntity card = new CardEntity();
        card.setActive(true);

        assertDoesNotThrow(() -> cardValidator.validateNotBlocked(card));
    }

    @Test
    void validateNotBlocked_inactiveCard_throwsCardException() {
        CardEntity card = new CardEntity();
        card.setActive(false);

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validateNotBlocked(card)
        );

        assertEquals(Constants.CARD_BLOCKED_OPERATION, exception.getMessage());
    }

    @Test
    void validateNotActive_inactiveCard_success() {
        CardEntity card = new CardEntity();
        card.setActive(false);

        assertDoesNotThrow(() -> cardValidator.validateNotActive(card));
    }

    @Test
    void validateNotActive_activeCard_throwsCardException() {
        CardEntity card = new CardEntity();
        card.setActive(true);

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validateNotActive(card)
        );

        assertEquals(Constants.CARD_ALREADY_ACTIVE, exception.getMessage());
    }

    @Test
    void validateNotExpired_validDate_success() {
        CardEntity card = new CardEntity();
        card.setExpirationDate(YearMonth.now().plusMonths(1));

        assertDoesNotThrow(() -> cardValidator.validateNotExpired(card));
    }

    @Test
    void validateNotExpired_expiredCard_throwsCardException() {
        CardEntity card = new CardEntity();
        card.setExpirationDate(YearMonth.now().minusMonths(1));

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validateNotExpired(card)
        );

        assertEquals(Constants.CARD_EXPIRED, exception.getMessage());
    }

    @Test
    void validatePositiveAmount_positive_success() {
        BigDecimal amount = BigDecimal.TEN;

        assertDoesNotThrow(() -> cardValidator.validatePositiveAmount(amount));
    }

    @Test
    void validatePositiveAmount_negative_throwsCardException() {
        BigDecimal amount = new BigDecimal("-5");

        CardException exception = assertThrows(
                CardException.class,
                () -> cardValidator.validatePositiveAmount(amount)
        );

        assertEquals(Constants.AMOUNT_NEGATIVE, exception.getMessage());
    }
}
