package com.nexos.backend.service;

import com.nexos.backend.dto.request.UpdateCardStateRequest;
import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.dto.request.RechargeBalanceRequest;
import com.nexos.backend.dto.response.CardResponse;
import com.nexos.backend.dto.response.CardTransactionsResponse;
import com.nexos.backend.exception.CardException;

public interface ICardService {

    CardResponse generateCard(GenerateCardRequest cardRequest) throws CardException;

    CardResponse activateCard(UpdateCardStateRequest activateRequest) throws CardException;

    CardResponse deleteCard(UpdateCardStateRequest updateCardStateRequest) throws CardException;

    CardResponse rechargeBalance(RechargeBalanceRequest rechargeBalanceRequest) throws CardException;

    CardResponse getCard(String numberCard) throws CardException;

    CardTransactionsResponse getCardTransactions(String numberCard) throws CardException;
}
