package com.nexos.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexos.backend.data.CardEntityTest;
import com.nexos.backend.data.TransactionEntityTest;
import com.nexos.backend.data.TransactionPurchaseTest;
import com.nexos.backend.data.TransactionVoidingTest;
import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.request.TransactionVoidingRequest;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.entity.TransactionEntity;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.repository.ITransactionRepository;
import com.nexos.backend.util.constants.Constants;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICardRepository cardRepository;

    @Autowired
    private ITransactionRepository transactionRepository;

    @Test
    void purchase_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        p.setAmount(BigDecimal.TEN);
        p = cardRepository.save(p);
        TransactionEntity transactionEntity = TransactionEntityTest.TRANSACION();
        p.addTransaction(transactionEntity);
        cardRepository.save(p);

        TransactionPurchaseRequest request = TransactionPurchaseTest.TRANSACTION_PURCHASE();

        mockMvc.perform(post("/transaction/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.TRANSACTION_CREATED))
                .andExpect(jsonPath("$.transactionDTO.amount").value(BigDecimal.TEN));
    }

    @Test
    void getTransaction_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        p.setAmount(BigDecimal.TEN);
        p = cardRepository.save(p);
        TransactionEntity transactionEntity = TransactionEntityTest.TRANSACION();
        p.addTransaction(transactionEntity);
        cardRepository.save(p);

        mockMvc.perform(get("/transaction/" + transactionEntity.getTransactionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionDTO.amount").value(BigDecimal.TEN))
                .andExpect(jsonPath("$.transactionDTO.card.numberCard").value(card.getNumberCard()));

    }

    @Test
    void voiding_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        p.setAmount(BigDecimal.TEN);
        p = cardRepository.save(p);
        TransactionEntity transactionEntity = TransactionEntityTest.TRANSACION();
        p.addTransaction(transactionEntity);
        cardRepository.save(p);
        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();
        mockMvc.perform(post("/transaction/voiding")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.TRANSACTION_ANNULLED))
                .andExpect(jsonPath("$.transactionDTO.annulled").value(true));
    }
}
