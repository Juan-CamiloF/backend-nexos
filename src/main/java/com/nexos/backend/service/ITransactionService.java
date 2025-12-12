package com.nexos.backend.service;

import com.nexos.backend.dto.request.TransactionVoidingRequest;
import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.response.TransactionResponse;
import com.nexos.backend.exception.TransactionException;

public interface ITransactionService {

    TransactionResponse purchase(TransactionPurchaseRequest transactionPurchaseRequest) throws TransactionException;

    TransactionResponse getTransaction(Long transactionId) throws TransactionException;

    TransactionResponse voiding(TransactionVoidingRequest transactionVoidingRequest) throws TransactionException;

}
