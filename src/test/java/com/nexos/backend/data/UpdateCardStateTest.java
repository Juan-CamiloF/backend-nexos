package com.nexos.backend.data;

import com.nexos.backend.dto.request.UpdateCardStateRequest;

public class UpdateCardStateTest {

    public static UpdateCardStateRequest UPDATE_CARD_DEBIT() {
        UpdateCardStateRequest updateCardStateRequest = new UpdateCardStateRequest();
        updateCardStateRequest.setNumberCard("1009429593097406");
        return updateCardStateRequest;
    }

}
