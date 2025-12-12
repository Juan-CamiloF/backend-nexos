package com.nexos.backend.data;

import com.nexos.backend.entity.CardEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class CardEntityTest {

    public static CardEntity CARD_DEBIT() {
        CardEntity card = new CardEntity();
        card.setNumberCard("1009429593097406");
        card.setAmount(BigDecimal.ZERO);
        card.setExpirationDate(YearMonth.now().plusYears(3));
        card.setAccountHolder("John Doe Debit");
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        return card;
    }

    public static CardEntity CARD_CREDIT() {
        CardEntity card = new CardEntity();
        card.setNumberCard("2009429593097406");
        card.setAmount(BigDecimal.ZERO);
        card.setExpirationDate(YearMonth.now().plusYears(3));
        card.setAccountHolder("John Doe Credit");
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        return card;
    }
}
