package com.nexos.backend.dto.response;

import com.nexos.backend.dto.CardDTO;
import com.nexos.backend.dto.TransactionWithoutCardDTO;

import java.util.List;

public class CardTransactionsResponse {

    private String message;

    private CardDTO card;

    private List<TransactionWithoutCardDTO> transactions;

    public CardTransactionsResponse(String message, CardDTO card, List<TransactionWithoutCardDTO> transactions) {
        this.message = message;
        this.card = card;
        this.transactions = transactions;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public CardDTO getCard() {
        return card;
    }

    public void setCard(CardDTO card) {
        this.card = card;
    }

    public List<TransactionWithoutCardDTO> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<TransactionWithoutCardDTO> transactions) {
        this.transactions = transactions;
    }

    @Override
    public String toString() {
        return "CardTransactionsResponse{" +
                "message='" + message + '\'' +
                ", card=" + card +
                ", transactions=" + transactions +
                '}';
    }
}
