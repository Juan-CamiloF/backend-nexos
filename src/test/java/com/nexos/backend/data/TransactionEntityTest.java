package com.nexos.backend.data;

import com.nexos.backend.entity.TransactionEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionEntityTest {

    public static TransactionEntity TRANSACION() {
        TransactionEntity transactionEntity = new TransactionEntity();
        transactionEntity.setTransactionId(1L);
        transactionEntity.setAmount(BigDecimal.TEN);
        transactionEntity.setDate(LocalDateTime.now());
        transactionEntity.setAnnulled(false);
        transactionEntity.setCard(CardEntityTest.CARD_DEBIT());
        return transactionEntity;
    }
}
