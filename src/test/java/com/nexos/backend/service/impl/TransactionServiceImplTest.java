package com.nexos.backend.service.impl;

import com.nexos.backend.data.CardEntityTest;
import com.nexos.backend.data.TransactionEntityTest;
import com.nexos.backend.data.TransactionPurchaseTest;
import com.nexos.backend.data.TransactionVoidingTest;
import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.request.TransactionVoidingRequest;
import com.nexos.backend.dto.response.TransactionResponse;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.entity.TransactionEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.exception.TransactionException;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.repository.ITransactionRepository;
import com.nexos.backend.service.ITransactionService;
import com.nexos.backend.service.validator.CardValidator;
import com.nexos.backend.service.validator.TransactionValidator;
import com.nexos.backend.util.constants.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceImplTest {

    private ITransactionService transactionService;

    private CardValidator cardValidator;

    private TransactionValidator transactionValidator;

    private ITransactionRepository transactionRepository;

    private ICardRepository cardRepository;

    @BeforeEach
    void setup() {
        cardValidator = mock(CardValidator.class);
        transactionValidator = mock(TransactionValidator.class);

        transactionRepository = mock(ITransactionRepository.class);
        cardRepository = mock(ICardRepository.class);

        transactionService = new TransactionServiceImpl(cardValidator, transactionValidator, transactionRepository, cardRepository);
    }

    @Test
    void purchase_success_returnsTransactionResponse() throws TransactionException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.TEN.add(BigDecimal.TEN));
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        TransactionPurchaseRequest request = TransactionPurchaseTest.TRANSACTION_PURCHASE();
        TransactionResponse response = transactionService.purchase(request);

        assertNotNull(response);
        assertEquals(Constants.TRANSACTION_CREATED, response.getMessage());
        assertEquals(BigDecimal.TEN, response.getTransactionDTO().getAmount());
        assertFalse(response.getTransactionDTO().isAnnulled());
        assertEquals(BigDecimal.TEN, response.getTransactionDTO().getCard().getAmount());

        verify(cardValidator).validatePositiveAmount(BigDecimal.TEN);
        verify(transactionValidator).validateNotNegative(BigDecimal.TEN.add(BigDecimal.TEN), BigDecimal.TEN);
        verify(cardValidator).validateNotBlocked(cardEntity);
        verify(cardValidator).validateNotExpired(cardEntity);
        verify(cardRepository).save(cardEntity);

    }

    @Test
    void purchase_validationFails_throwsTransactionException() throws TransactionException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.TEN.add(BigDecimal.TEN));
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        TransactionPurchaseRequest request = TransactionPurchaseTest.TRANSACTION_PURCHASE();
        doThrow(new TransactionException(Constants.TRANSACTION_ERROR_AMOUNT))
                .when(transactionValidator)
                .validateNotNegative(any(), any());

        TransactionException ex = assertThrows(TransactionException.class, () -> {
            transactionService.purchase(request);
        });

        assertEquals(Constants.TRANSACTION_ERROR_AMOUNT, ex.getMessage());
    }

    @Test
    void purchase_unexpectedException_throwsGeneralError() throws TransactionException {
        TransactionPurchaseRequest request = TransactionPurchaseTest.TRANSACTION_PURCHASE();
        when(cardRepository.findByNumberCard(any(String.class)))
                .thenThrow(new RuntimeException("Error inesperado"));
        TransactionException ex = assertThrows(TransactionException.class, () -> {
            transactionService.purchase(request);
        });
        assertEquals(Constants.TRANSACTION_ERROR_PURCHASE, ex.getMessage());
    }

    @Test
    void voiding_success_returnsTransactionResponse() throws TransactionException, CardException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.ZERO);
        cardEntity.setTransactions(List
                .of(TransactionEntityTest.TRANSACION()));
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();

        TransactionResponse response = transactionService.voiding(request);

        assertNotNull(response);
        assertEquals(Constants.TRANSACTION_ANNULLED, response.getMessage());
        assertTrue(cardEntity.getTransactions().get(0).isAnnulled());
        assertEquals(BigDecimal.TEN, response.getTransactionDTO().getCard().getAmount());

        verify(transactionValidator).validateDateCancelOperation(cardEntity.getTransactions().get(0).getDate());
        verify(transactionValidator).validateStateVoiding(cardEntity.getTransactions().get(0));
        verify(cardRepository).save(cardEntity);
    }

    @Test
    void voiding_cardNotFound_throwsTransactionException() throws CardException {
        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(null);
        doThrow(new CardException(Constants.CARD_NOT_FOUND))
                .when(cardValidator)
                .validateCardExists(null);

        CardException ex = assertThrows(CardException.class, () ->
                transactionService.voiding(request)
        );

        assertEquals(Constants.CARD_NOT_FOUND, ex.getMessage());
    }

    @Test
    void voiding_transactionNotFound_throwsTransactionException() throws CardException, TransactionException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.ZERO);
        cardEntity.setTransactions(List
                .of());
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);
        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();

        TransactionException ex = assertThrows(TransactionException.class, () ->
                transactionService.voiding(request)
        );

        assertEquals(Constants.TRANSACTION_NOT_FOUND, ex.getMessage());
    }

    @Test
    void voiding_validationFails_throwsTransactionException() throws CardException, TransactionException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.ZERO);
        cardEntity.setTransactions(List
                .of(TransactionEntityTest.TRANSACION()));
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        doThrow(new TransactionException(Constants.TRANSACTION_DATE_ANULATION))
                .when(transactionValidator)
                .validateDateCancelOperation(any());

        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();
        TransactionException ex = assertThrows(TransactionException.class, () ->
                transactionService.voiding(request)
        );

        assertEquals(Constants.TRANSACTION_DATE_ANULATION, ex.getMessage());
    }

    @Test
    void voiding_saveError_throwsTransactionException() throws CardException, TransactionException {
        CardEntity cardEntity = CardEntityTest.CARD_DEBIT();
        cardEntity.setAmount(BigDecimal.ZERO);
        cardEntity.setTransactions(List
                .of(TransactionEntityTest.TRANSACION()));
        Optional<CardEntity> card = Optional.of(cardEntity);
        when(cardRepository.findByNumberCard(any(String.class))).thenReturn(card);
        when(cardValidator.validateCardExists(card)).thenReturn(cardEntity);

        doThrow(new RuntimeException("DB ERROR"))
                .when(cardRepository)
                .save(cardEntity);

        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();
        TransactionException ex = assertThrows(TransactionException.class, () ->
                transactionService.voiding(request)
        );

        assertEquals(Constants.TRANSACTION_ERROR_ANULATION, ex.getMessage());
    }

    @Test
    void voiding_unexpectedException_throwsGeneralError() throws CardException {
        TransactionVoidingRequest request = TransactionVoidingTest.TRANSACTION_VOIDING();
        when(cardRepository.findByNumberCard(any(String.class)))
                .thenThrow(new RuntimeException("Unexpected"));

        TransactionException ex = assertThrows(TransactionException.class, () ->
                transactionService.voiding(request)
        );

        assertEquals(Constants.TRANSACTION_ERROR_ANULATION, ex.getMessage());
    }

    @Test
    void getTransaction_success_returnsResponse() throws TransactionException {
        TransactionEntity transactionEntity = TransactionEntityTest.TRANSACION();
        Optional<TransactionEntity> transaction = Optional.of(transactionEntity);
        when(transactionRepository.findByTransactionId(transactionEntity.getTransactionId()))
                .thenReturn(Optional.of(transactionEntity));

        when(transactionValidator.validateTransactionExists(transaction))
                .thenReturn(transactionEntity);

        TransactionResponse response = transactionService.getTransaction(transactionEntity.getTransactionId());

        assertNotNull(response);
        assertEquals(Constants.TRANSACTION_INFO, response.getMessage());
        assertEquals(transactionEntity.getTransactionId(), response.getTransactionDTO().getTransactionId());

        verify(transactionRepository).findByTransactionId(transactionEntity.getTransactionId());
        verify(transactionValidator).validateTransactionExists(transaction);
    }

    @Test
    void getTransaction_transactionNotFound_throwsTransactionException() throws TransactionException {
        Long transactionId = 10L;

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.empty());

        when(transactionValidator.validateTransactionExists(Optional.empty()))
                .thenThrow(new TransactionException(Constants.TRANSACTION_NOT_FOUND));

        TransactionException exception = assertThrows(
                TransactionException.class,
                () -> transactionService.getTransaction(transactionId)
        );

        assertEquals(Constants.TRANSACTION_NOT_FOUND, exception.getMessage());

        verify(transactionRepository).findByTransactionId(transactionId);
        verify(transactionValidator).validateTransactionExists(Optional.empty());
    }

    @Test
    void getTransaction_unexpectedException_throwsGeneralError() throws TransactionException {
        Long transactionId = 10L;

        when(transactionRepository.findByTransactionId(transactionId))
                .thenThrow(new RuntimeException("Unexpected error"));

        TransactionException exception = assertThrows(
                TransactionException.class,
                () -> transactionService.getTransaction(transactionId)
        );

        assertEquals(Constants.TRANSACTION_ERROR_INFO, exception.getMessage());

        verify(transactionRepository).findByTransactionId(transactionId);
    }
}
