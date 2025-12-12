package com.nexos.backend.service.impl;

import com.nexos.backend.dto.CardDTO;
import com.nexos.backend.dto.TransactionDTO;
import com.nexos.backend.dto.request.TransactionVoidingRequest;
import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.response.TransactionResponse;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.entity.TransactionEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.exception.TransactionException;
import com.nexos.backend.mapper.CardMapper;
import com.nexos.backend.mapper.TransactionMapper;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.repository.ITransactionRepository;
import com.nexos.backend.service.ITransactionService;
import com.nexos.backend.service.validator.CardValidator;
import com.nexos.backend.service.validator.TransactionValidator;
import com.nexos.backend.util.constants.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TransactionServiceImpl implements ITransactionService {

    private final CardValidator cardValidator;

    private final TransactionValidator transactionValidator;

    private final ITransactionRepository transactionRepository;

    private final ICardRepository cardRepository;

    private final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    public TransactionServiceImpl(CardValidator cardValidator, TransactionValidator transactionValidator,
                                  ITransactionRepository transactionRepository, ICardRepository cardRepository) {
        this.cardValidator = cardValidator;
        this.transactionValidator = transactionValidator;
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
    }

    @Override
    public TransactionResponse purchase(TransactionPurchaseRequest transactionPurchaseRequest)
            throws TransactionException {
        try {
            CardEntity card = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(transactionPurchaseRequest.getNumberCard())
            );

            cardValidator.validatePositiveAmount(transactionPurchaseRequest.getAmount());
            transactionValidator.validateNotNegative(card.getAmount(), transactionPurchaseRequest.getAmount());
            cardValidator.validateNotBlocked(card);
            cardValidator.validateNotExpired(card);

            TransactionEntity transactionEntity = new TransactionEntity();
            transactionEntity.setAmount(transactionPurchaseRequest.getAmount());
            transactionEntity.setTransactionId(this.generateTransactionId());
            transactionEntity.setDescription(transactionPurchaseRequest.getDescription());
            transactionEntity.setDate(LocalDateTime.now());
            transactionEntity.setAnnulled(false);

            card.setAmount(card.getAmount().subtract(transactionPurchaseRequest.getAmount()));
            card.setUpdatedAt(LocalDateTime.now());
            card.addTransaction(transactionEntity);
            cardRepository.save(card);

            CardDTO cardDTO = CardMapper.INSTANCE.toDto(card);
            TransactionDTO transactionDTO = TransactionMapper.INSTANCE.toDto(transactionEntity);
            transactionDTO.setCard(cardDTO);

            return new TransactionResponse(Constants.TRANSACTION_CREATED, transactionDTO);
        } catch (TransactionException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new TransactionException(Constants.TRANSACTION_ERROR_PURCHASE);
        }

    }

    @Override
    public TransactionResponse getTransaction(Long transactionId) throws TransactionException {
        try {
            TransactionEntity transactionEntity = transactionValidator.validateTransactionExists(
                    transactionRepository.findByTransactionId(transactionId)
            );
            return new TransactionResponse(Constants.TRANSACTION_INFO, TransactionMapper.INSTANCE.toDto(transactionEntity));
        } catch (TransactionException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new TransactionException(Constants.TRANSACTION_ERROR_INFO);
        }
    }

    @Override
    public TransactionResponse voiding(TransactionVoidingRequest transactionVoidingRequest) throws TransactionException {
        try {

            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(transactionVoidingRequest.getNumberCard())
            );

            cardValidator.validateNotBlocked(cardEntity);
            cardValidator.validateNotExpired(cardEntity);

            TransactionEntity transactionEntity = cardEntity.getTransactions().stream()
                    .filter(transactionFilter -> transactionFilter.getTransactionId().equals(transactionVoidingRequest.getTransactionId()))
                    .findFirst()
                    .orElseThrow(() -> new TransactionException(Constants.TRANSACTION_NOT_FOUND));

            transactionValidator.validateDateCancelOperation(transactionEntity.getDate());
            transactionValidator.validateStateVoiding(transactionEntity);

            transactionEntity.setAnnulled(true);
            cardEntity.setAmount(cardEntity.getAmount().add(transactionEntity.getAmount()));

            cardRepository.save(cardEntity);

            CardDTO cardDTO = CardMapper.INSTANCE.toDto(cardEntity);
            TransactionDTO transactionDTO = TransactionMapper.INSTANCE.toDto(transactionEntity);
            transactionDTO.setCard(cardDTO);

            return new TransactionResponse(Constants.TRANSACTION_ANNULLED, transactionDTO);
        } catch (TransactionException | CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new TransactionException(Constants.TRANSACTION_ERROR_ANULATION);
        }
    }

    private Long generateTransactionId() {
        long nano = System.nanoTime();
        int random = ThreadLocalRandom.current().nextInt(10000, 99999);
        return Long.parseLong(nano + "" + random);
    }

}
