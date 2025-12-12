package com.nexos.backend.dto.request;

public class TransactionVoidingRequest {

    private String numberCard;

    private Long transactionId;

    public String getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(String numberCard) {
        this.numberCard = numberCard;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    @Override
    public String toString() {
        return "TransactionAnulationRequest{" +
                "numberCard='" + numberCard + '\'' +
                ", transactionId=" + transactionId +
                '}';
    }
}
