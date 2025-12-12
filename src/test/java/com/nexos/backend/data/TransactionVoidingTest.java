package com.nexos.backend.data;

import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.request.TransactionVoidingRequest;

import java.math.BigDecimal;

public class TransactionVoidingTest {

    public static TransactionVoidingRequest TRANSACTION_VOIDING() {
        TransactionVoidingRequest transactionVoidingRequest = new TransactionVoidingRequest();
        transactionVoidingRequest.setTransactionId(106490233224914911L);
        transactionVoidingRequest.setNumberCard("1009429593097406");
        return transactionVoidingRequest;
    }

}
