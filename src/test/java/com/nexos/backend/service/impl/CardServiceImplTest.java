package com.nexos.backend.service.impl;

import com.nexos.backend.data.CardEntityTest;
import com.nexos.backend.data.RechargeBalanceTest;
import com.nexos.backend.data.UpdateCardStateTest;
import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.dto.request.RechargeBalanceRequest;
import com.nexos.backend.dto.request.UpdateCardStateRequest;
import com.nexos.backend.dto.response.CardResponse;
import com.nexos.backend.dto.response.CardTransactionsResponse;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.service.ICardService;
import com.nexos.backend.data.GenerateCardTest;
import com.nexos.backend.service.validator.CardValidator;
import com.nexos.backend.util.constants.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    private ICardService cardService;

    private CardValidator cardValidator;

    private ICardRepository cardRepository;

    @BeforeEach
    void setup() {
        cardValidator = mock(CardValidator.class);
        cardRepository = mock(ICardRepository.class);

        cardService = new CardServiceImpl(cardValidator, cardRepository);
    }

    @Test
    void generateCardDebit_success() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        when(cardRepository.save(any(CardEntity.class))).thenReturn(cardEntity);
        GenerateCardRequest request = GenerateCardTest.GENERATE_CARD_DEBIT();
        CardResponse test = cardService.generateCard(request);
        assertNotNull(test);
        assertTrue(test.getCard().getNumberCard().length() >= 8);
        assertEquals("1", test.getCard().getNumberCard().substring(0, 1));
        assertEquals(test.getCard().getAmount(), cardEntity.getAmount());
        assertEquals(test.getCard().getAccountHolder(), cardEntity.getAccountHolder());
        assertEquals(test.getCard().getExpirationDate(), cardEntity.getExpirationDate());
        assertFalse(test.getCard().isActive());
        assertEquals(Constants.CARD_CREATED, test.getMessage());
        verify(cardRepository).save(any(CardEntity.class));
    }

    @Test
    void generateCardCredit_success() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_CREDIT();
        when(cardRepository.save(any(CardEntity.class))).thenReturn(cardEntity);
        GenerateCardRequest request = GenerateCardTest.GENERATE_CARD_CREDIT();
        CardResponse test = cardService.generateCard(request);
        assertNotNull(test);
        assertTrue(test.getCard().getNumberCard().length() >= 8);
        assertEquals("2", test.getCard().getNumberCard().substring(0, 1));
        assertEquals(test.getCard().getAmount(), cardEntity.getAmount());
        assertEquals(test.getCard().getAccountHolder(), cardEntity.getAccountHolder());
        assertEquals(test.getCard().getExpirationDate(), cardEntity.getExpirationDate());
        assertFalse(test.getCard().isActive());
        assertEquals(Constants.CARD_CREATED, test.getMessage());
        verify(cardRepository).save(any(CardEntity.class));
    }

    @Test
    void generateCardDebit_failed1() throws CardException {

        when(cardRepository.save(any(CardEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"))
                .thenThrow(new DataIntegrityViolationException("duplicate"))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        GenerateCardRequest request = GenerateCardTest.GENERATE_CARD_DEBIT();

        assertThrows(CardException.class, () -> {
            cardService.generateCard(request);  // el método que contiene tu lógica
        });

        verify(cardRepository, times(3)).save(any(CardEntity.class));
    }

    @Test
    void generateCardDebit_failed2() throws CardException {

        GenerateCardRequest request = mock(GenerateCardRequest.class);
        when(request.getType()).thenThrow(new RuntimeException("Unexpected error"));
        assertThrows(CardException.class, () -> {
            cardService.generateCard(request);
        });

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.generateCard(request);
        });
        assertEquals(Constants.CARD_ERROR_CREATED, ex.getMessage());
    }

    @Test
    void activateCard_success() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardResponse response = cardService.activateCard(request);

        assertNotNull(response);
        assertEquals(Constants.CARD_UPDATED, response.getMessage());
        assertTrue(response.getCard().isActive());
        verify(cardRepository).save(any(CardEntity.class));
    }

    @Test
    void activateCard_alreadyActive_throwsException() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        doThrow(new CardException(Constants.CARD_ALREADY_ACTIVE))
                .when(cardValidator).validateNotActive(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardException ex = assertThrows(CardException.class,
                () -> cardService.activateCard(request));

        assertEquals(Constants.CARD_ALREADY_ACTIVE, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardRepository, never()).save(any(CardEntity.class));
    }

    @Test
    void activateCard_expiredCard_throwsException() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        doThrow(new CardException(Constants.CARD_EXPIRED))
                .when(cardValidator).validateNotExpired(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardException ex = assertThrows(CardException.class,
                () -> cardService.activateCard(request));

        assertEquals(Constants.CARD_EXPIRED, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardRepository, never()).save(any(CardEntity.class));
    }

    @Test
    void activateCard_cardNotFound_throwsException() throws CardException {
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(null);

        doThrow(new CardException(Constants.CARD_NOT_FOUND))
                .when(cardValidator).validateCardExists(null);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardException ex = assertThrows(CardException.class,
                () -> cardService.activateCard(request));

        assertEquals(Constants.CARD_NOT_FOUND, ex.getMessage());
    }

    @Test
    void activateCard_unexpectedException_throwsGeneralError() throws CardException {

        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        doThrow(new RuntimeException("Unexpected error"))
                .when(cardValidator).validateNotActive(cardEntity);

        CardException ex = assertThrows(CardException.class,
                () -> cardService.activateCard(request));

        assertEquals(Constants.CARD_ERROR_ACTIVATE, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardRepository, never()).save(any(CardEntity.class));
    }

    @Test
    void deleteCard_success() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardResponse response = cardService.deleteCard(request);

        assertNotNull(response);
        assertEquals(Constants.CARD_BLOCKED, response.getMessage());
        assertFalse(response.getCard().isActive());
        verify(cardRepository).save(any(CardEntity.class));
    }

    @Test
    void deleteCard_cardDoesNotExist_throwsCardException() throws CardException {
        when(cardRepository.findByNumberCard(any(String.class)))
                .thenReturn(Optional.empty());

        when(cardValidator.validateCardExists(Optional.empty()))
                .thenThrow(new CardException(Constants.CARD_NOT_FOUND));

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        assertThrows(CardException.class, () -> cardService.deleteCard(request));
    }

    @Test
    void deleteCard_alreadyInactive_throwsException() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(false);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        doThrow(new CardException(Constants.CARD_ALREADY_BLOCKED))
                .when(cardValidator).validateNotActive(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        CardException ex = assertThrows(CardException.class,
                () -> cardService.activateCard(request));

        assertEquals(Constants.CARD_ALREADY_BLOCKED, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardRepository, never()).save(any(CardEntity.class));
    }

    @Test
    void deleteCard_unexpectedException_throwsGeneralError() throws CardException {

        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        UpdateCardStateRequest request = UpdateCardStateTest.UPDATE_CARD_DEBIT();

        doThrow(new RuntimeException("Unexpected error"))
                .when(cardValidator).validateActive(cardEntity);

        CardException ex = assertThrows(CardException.class,
                () -> cardService.deleteCard(request));

        assertEquals(Constants.CARD_ERROR_BLOCKED, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardRepository, never()).save(any(CardEntity.class));
    }

    @Test
    void getCard_success_returnsCardResponse() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        CardResponse test = cardService.getCard(cardEntity.getNumberCard());

        assertNotNull(test);
        assertEquals(Constants.CARD_INFO, test.getMessage());
        assertEquals(cardEntity.getNumberCard(), test.getCard().getNumberCard());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardValidator).validateCardExists(any());
    }

    @Test
    void getCard_cardNotFound_throwsCardException() throws CardException {
        String numberCard = "9999999999999999";

        when(cardRepository.findByNumberCard(numberCard)).thenReturn(null);
        doThrow(new CardException(Constants.CARD_NOT_FOUND))
                .when(cardValidator)
                .validateCardExists(null);

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.getCard(numberCard);
        });

        assertEquals(Constants.CARD_NOT_FOUND, ex.getMessage());

        verify(cardRepository).findByNumberCard(numberCard);
        verify(cardValidator).validateCardExists(null);
    }

    @Test
    void getCard_unexpectedException_throwsGeneralError() throws CardException {
        String numberCard = "9999999999999999";

        when(cardRepository.findByNumberCard(numberCard))
                .thenThrow(new RuntimeException("Error inesperado"));

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.getCard(numberCard);
        });

        assertEquals(Constants.CARD_ERROR_INFO, ex.getMessage());

        verify(cardRepository).findByNumberCard(numberCard);
    }

    @Test
    void getCardTransactions_success_returnsCardResponse() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        cardEntity.setTransactions(new ArrayList<>());
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        CardTransactionsResponse test = cardService.getCardTransactions(cardEntity.getNumberCard());

        assertNotNull(test);
        assertEquals(Constants.CARD_INFO, test.getMessage());
        assertEquals(cardEntity.getNumberCard(), test.getCard().getNumberCard());
        assertTrue(test.getTransactions().isEmpty());
        verify(cardRepository).findByNumberCard(any(String.class));
        verify(cardValidator).validateCardExists(any());
    }

    @Test
    void getCardTransactions_cardNotFound_throwsCardException() throws CardException {
        String numberCard = "9999999999999999";

        when(cardRepository.findByNumberCard(numberCard)).thenReturn(null);
        doThrow(new CardException(Constants.CARD_NOT_FOUND))
                .when(cardValidator)
                .validateCardExists(null);

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.getCardTransactions(numberCard);
        });

        assertEquals(Constants.CARD_NOT_FOUND, ex.getMessage());

        verify(cardRepository).findByNumberCard(numberCard);
        verify(cardValidator).validateCardExists(null);
    }

    @Test
    void getCardTransactions_unexpectedException_throwsGeneralError() throws CardException {
        String numberCard = "9999999999999999";

        when(cardRepository.findByNumberCard(numberCard))
                .thenThrow(new RuntimeException("Error inesperado"));

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.getCardTransactions(numberCard);
        });

        assertEquals(Constants.CARD_ERROR_INFO, ex.getMessage());

        verify(cardRepository).findByNumberCard(numberCard);
    }

    @Test
    void rechargeBalance_success_returnsCardResponse() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        RechargeBalanceRequest request = RechargeBalanceTest.UPDATE_CARD_DEBIT();

        CardResponse response = cardService.rechargeBalance(request);
        assertNotNull(response);
        assertEquals(Constants.CARD_RECHARGE, response.getMessage());
        assertEquals(request.getBalance(), response.getCard().getAmount());

        verify(cardValidator).validateCardExists(card);
        verify(cardValidator).validateNotBlocked(cardEntity);
        verify(cardValidator).validateNotExpired(cardEntity);
        verify(cardValidator).validatePositiveAmount(BigDecimal.TEN);
        verify(cardRepository).save(cardEntity);
    }

    @Test
    void rechargeBalance_validationFails_throwsCardException() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        Optional<CardEntity> card = Optional.of(cardEntity);

        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        RechargeBalanceRequest request = RechargeBalanceTest.UPDATE_CARD_DEBIT();

        doThrow(new CardException(Constants.CARD_BLOCKED_OPERATION))
                .when(cardValidator)
                .validateNotBlocked(cardEntity);
        CardException ex = assertThrows(CardException.class, () -> {
            cardService.rechargeBalance(request);
        });

        assertEquals(Constants.CARD_BLOCKED_OPERATION, ex.getMessage());
        verify(cardValidator).validateNotBlocked(cardEntity);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void rechargeBalance_unexpectedException_throwsGeneralError() throws CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setActive(true);
        when(cardRepository.findByNumberCard(any(String.class)))
                .thenThrow(new RuntimeException("Error inesperado"));

        RechargeBalanceRequest request = RechargeBalanceTest.UPDATE_CARD_DEBIT();

        CardException ex = assertThrows(CardException.class, () -> {
            cardService.rechargeBalance(request);
        });
        assertEquals(Constants.CARD_ERROR_RECHARGE, ex.getMessage());
        verify(cardRepository).findByNumberCard(any(String.class));
    }

}
