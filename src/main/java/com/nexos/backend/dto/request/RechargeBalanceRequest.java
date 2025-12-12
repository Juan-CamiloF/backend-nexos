package com.nexos.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class RechargeBalanceRequest {

    @NotBlank
    private String numberCard;

    @NotNull
    private BigDecimal balance;

    public String getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(String numberCard) {
        this.numberCard = numberCard;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "RechargeBalanceRequest{" +
                "number='" + numberCard + '\'' +
                ", balance=" + balance +
                '}';
    }
}
