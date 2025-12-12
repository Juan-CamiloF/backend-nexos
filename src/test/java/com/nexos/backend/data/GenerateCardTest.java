package com.nexos.backend.data;

import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.util.enums.ECardType;

public class GenerateCardTest {

    public static GenerateCardRequest GENERATE_CARD_DEBIT() {
        GenerateCardRequest generateCardRequest = new GenerateCardRequest();
        generateCardRequest.setType(ECardType.DEBIT);
        generateCardRequest.setAccountHolder("John Doe Debit");
        return generateCardRequest;
    }

    public static GenerateCardRequest GENERATE_CARD_CREDIT() {
        GenerateCardRequest generateCardRequest = new GenerateCardRequest();
        generateCardRequest.setType(ECardType.CREDIT);
        generateCardRequest.setAccountHolder("John Doe Credit");
        return generateCardRequest;
    }
}
