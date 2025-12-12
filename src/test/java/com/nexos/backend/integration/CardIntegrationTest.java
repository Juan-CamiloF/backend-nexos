package com.nexos.backend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexos.backend.data.*;
import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.dto.request.RechargeBalanceRequest;
import com.nexos.backend.dto.request.UpdateCardStateRequest;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.entity.TransactionEntity;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.util.constants.Constants;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CardIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICardRepository cardRepository;
    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void generateCard_success_returns200_andPersistsCard() throws Exception {
        GenerateCardRequest request = GenerateCardTest.GENERATE_CARD_DEBIT();


        String json = objectMapper.writeValueAsString(request);

        // Act
        MvcResult result = mockMvc.perform(
                        post("/card/number")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.CARD_CREATED))
                .andReturn();

        List<CardEntity> cards = cardRepository.findAll();
        assertFalse(cards.isEmpty());

        CardEntity saved = cards.get(0);
        assertEquals(request.getAccountHolder(), saved.getAccountHolder());
        assertNotNull(saved.getNumberCard());
        assertEquals(BigDecimal.ZERO, saved.getAmount());
        assertFalse(saved.isActive());
    }

    @Test
    void activateCard_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();
        cardRepository.save(card);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();
        mockMvc.perform(
                        post("/card/enroll")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.CARD_UPDATED));

        CardEntity updated = cardRepository.findByNumberCard(card.getNumberCard()).get();
        assertTrue(updated.isActive());
    }

    @Test
    void deleteCard_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        cardRepository.save(p);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();
        mockMvc.perform(
                        delete("/card/delete")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.CARD_BLOCKED));

        CardEntity updated = cardRepository.findByNumberCard(card.getNumberCard()).get();
        assertFalse(updated.isActive());
    }

    @Test
    void rechargeBalance_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        cardRepository.save(p);
        RechargeBalanceRequest req = RechargeBalanceTest.UPDATE_CARD_DEBIT();
        mockMvc.perform(
                        post("/card/balance")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.CARD_RECHARGE));

        CardEntity updated = cardRepository.findByNumberCard(card.getNumberCard()).get();
        assertEquals(BigDecimal.TEN, updated.getAmount());
    }

    @Test
    void getCard_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();
        cardRepository.save(card);
        mockMvc.perform(
                        get("/card/balance/" + card.getNumberCard()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(Constants.CARD_INFO))
                .andExpect(jsonPath("$.card.numberCard").value(card.getNumberCard()))
                .andExpect(jsonPath("$.card.amount").value(card.getAmount()));
    }

    @Test
    void getCardTransactions_ok() throws Exception {
        CardEntity card = CardEntityTest.CARD_DEBIT();

        CardEntity p = cardRepository.save(card);
        p.setActive(true);
        p = cardRepository.save(p);
        TransactionEntity transactionEntity = TransactionEntityTest.TRANSACION();
        p.addTransaction(transactionEntity);
        cardRepository.save(p);
        mockMvc.perform(
                        get("/card/transactions/" + card.getNumberCard()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.card.numberCard").value(card.getNumberCard()))
                .andExpect(jsonPath("$.transactions.length()").value(1))
                .andExpect(jsonPath("$.transactions[0].amount").value(10));
    }

}
