package com.nexos.backend.dto.request;

public class UpdateCardStateRequest {

    private String numberCard;

    public String getNumberCard() {
        return numberCard;
    }

    public void setNumberCard(String numberCard) {
        this.numberCard = numberCard;
    }

    @Override
    public String toString() {
        return "ActivateCardRequest{" +
                "numberCard='" + numberCard + '\'' +
                '}';
    }
}
