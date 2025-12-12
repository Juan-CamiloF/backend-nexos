package com.nexos.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransactionPurchaseRequest {

    @NotBlank
    private String numberCard;

    @NotBlank
    private String description;

    @NotNull
    private BigDecimal amount;

    public String getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(String numberCard) {
        this.numberCard = numberCard;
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

    @Override
    public String toString() {
        return "TransactionPurchaseRequest{" +
                "numberCard='" + numberCard + '\'' +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                '}';
    }
}
