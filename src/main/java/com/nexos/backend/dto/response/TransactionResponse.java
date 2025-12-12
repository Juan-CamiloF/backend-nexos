package com.nexos.backend.dto.response;

import com.nexos.backend.dto.TransactionDTO;

public class TransactionResponse {

    private String message;

    private TransactionDTO transactionDTO;

    public TransactionResponse(String message, TransactionDTO transactionDTO) {
        this.message = message;
        this.transactionDTO = transactionDTO;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public TransactionDTO getTransactionDTO() {
        return transactionDTO;
    }

    public void setTransactionDTO(TransactionDTO transactionDTO) {
        this.transactionDTO = transactionDTO;
    }

    @Override
    public String toString() {
        return "TransactionResponse{" +
                "message='" + message + '\'' +
                ", transactionDTO=" + transactionDTO +
                '}';
    }
}
