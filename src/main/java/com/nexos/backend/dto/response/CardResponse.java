package com.nexos.backend.dto.response;


import com.nexos.backend.dto.CardDTO;

public class CardResponse {

    private String message;

    private CardDTO card;

    public CardResponse(String message, CardDTO card) {
        this.message = message;
        this.card = card;
    }

    public CardDTO getCard() {
        return card;
    }

    public void setCard(CardDTO card) {
        this.card = card;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "CardResponse{" +
                "message='" + message + '\'' +
                ", card=" + card +
                '}';
    }
}
