package com.nexos.backend.util.enums;

public enum ECardType {
    DEBIT(1),
    CREDIT(2);

    private final int prefix;

    ECardType(int prefix) {
        this.prefix = prefix;
    }

    public int getPrefix() {
        return prefix;
    }
}
