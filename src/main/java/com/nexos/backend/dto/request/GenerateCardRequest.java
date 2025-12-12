package com.nexos.backend.dto.request;

import com.nexos.backend.util.enums.ECardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class GenerateCardRequest {

    @NotBlank
    private String accountHolder;

    @NotNull
    private ECardType type;

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public ECardType getType() {
        return type;
    }

    public void setType(ECardType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "CardRequest{" +
                "accountHolder='" + accountHolder + '\'' +
                ", type=" + type +
                '}';
    }
}
