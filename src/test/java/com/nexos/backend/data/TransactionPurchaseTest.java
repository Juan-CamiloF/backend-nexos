package com.nexos.backend.data;

import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransactionPurchaseTest {

    public static TransactionPurchaseRequest TRANSACTION_PURCHASE() {
        TransactionPurchaseRequest transactionPurchaseRequest = new TransactionPurchaseRequest();
        transactionPurchaseRequest.setAmount(BigDecimal.TEN);
        transactionPurchaseRequest.setNumberCard("1009429593097406");
        transactionPurchaseRequest.setDescription("Descripción");
        return transactionPurchaseRequest;
    }

}
