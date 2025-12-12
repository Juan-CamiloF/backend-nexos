package com.nexos.backend.data;

import com.nexos.backend.dto.request.RechargeBalanceRequest;

import java.math.BigDecimal;

public class RechargeBalanceTest {

    public static RechargeBalanceRequest UPDATE_CARD_DEBIT() {
        RechargeBalanceRequest rechargeBalanceRequest = new RechargeBalanceRequest();
        rechargeBalanceRequest.setNumberCard("1009429593097406");
        rechargeBalanceRequest.setBalance(BigDecimal.TEN);
        return rechargeBalanceRequest;
    }

}
