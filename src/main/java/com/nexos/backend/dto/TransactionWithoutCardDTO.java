package com.nexos.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionWithoutCardDTO {

    private Long transactionId;

    private String description;

    private BigDecimal amount;

    private LocalDateTime date;

    private boolean isAnnulled;

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public boolean isAnnulled() {
        return isAnnulled;
    }

    public void setAnnulled(boolean annulled) {
        isAnnulled = annulled;
    }

    @Override
    public String toString() {
        return "TransactionDTO{" +
                "transactionId=" + transactionId +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", date=" + date +
                ", isAnnulled=" + isAnnulled +
                '}';
    }
}
