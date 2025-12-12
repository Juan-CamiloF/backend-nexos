package com.nexos.backend.service.impl;

import com.nexos.backend.dto.CardDTO;
import com.nexos.backend.dto.TransactionWithoutCardDTO;
import com.nexos.backend.dto.request.UpdateCardStateRequest;
import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.dto.request.RechargeBalanceRequest;
import com.nexos.backend.dto.response.CardResponse;
import com.nexos.backend.dto.response.CardTransactionsResponse;
import com.nexos.backend.entity.CardEntity;
import com.nexos.backend.exception.CardException;
import com.nexos.backend.mapper.CardMapper;
import com.nexos.backend.mapper.TransactionMapper;
import com.nexos.backend.repository.ICardRepository;
import com.nexos.backend.service.ICardService;
import com.nexos.backend.service.validator.CardValidator;
import com.nexos.backend.util.constants.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class CardServiceImpl implements ICardService {

    private final CardValidator cardValidator;

    private final ICardRepository cardRepository;

    private final Logger logger = LoggerFactory.getLogger(CardServiceImpl.class);

    public CardServiceImpl(CardValidator cardValidator, ICardRepository cardRepository) {
        this.cardValidator = cardValidator;
        this.cardRepository = cardRepository;
    }

    @Override
    public CardResponse generateCard(GenerateCardRequest cardRequest) throws CardException {
        CardEntity card = new CardEntity();
        try {
            String number = this.generateNumber(cardRequest.getType().getPrefix());
            card.setNumberCard(number);
            card.setAccountHolder(cardRequest.getAccountHolder());
            card.setAmount(BigDecimal.ZERO);
            card.setExpirationDate(YearMonth.now().plusYears(3));

            boolean saved = false;

            /*
             * Se realizan 3 intentos de persistir la tarjeta si el número de tarjeta esta repetido
             */
            for (int i = 0; i < 3; i++) {
                try {
                    logger.info("Intento #{} para generar una nuevo número de tarjeta", i);
                    cardRepository.save(card);
                    saved = true;
                    break;
                } catch (DataIntegrityViolationException ex) {
                    // Numero duplicado -> generar otro
                    card.setNumberCard(this.generateNumber(cardRequest.getType().getPrefix()));
                }
            }

            if (!saved) {
                throw new CardException(Constants.CARD_ERROR_GENERATED);
            }

            return new CardResponse(Constants.CARD_CREATED, CardMapper.INSTANCE.toDto(card));
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_CREATED);
        }
    }

    @Override
    public CardResponse activateCard(UpdateCardStateRequest activateRequest) throws CardException {
        try {
            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(activateRequest.getNumberCard())
            );

            cardValidator.validateNotActive(cardEntity);
            cardValidator.validateNotExpired(cardEntity);

            cardEntity.setActive(true);
            cardEntity.setUpdatedAt(LocalDateTime.now());

            cardRepository.save(cardEntity);

            return new CardResponse(Constants.CARD_UPDATED, CardMapper.INSTANCE.toDto(cardEntity));
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_ACTIVATE);
        }
    }

    @Override
    public CardResponse deleteCard(UpdateCardStateRequest updateCardStateRequest) throws CardException {
        try {
            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(updateCardStateRequest.getNumberCard())
            );

            cardValidator.validateActive(cardEntity);

            cardEntity.setActive(false);
            cardEntity.setUpdatedAt(LocalDateTime.now());
            cardRepository.save(cardEntity);
            return new CardResponse(Constants.CARD_BLOCKED, CardMapper.INSTANCE.toDto(cardEntity));
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_BLOCKED);
        }
    }

    @Override
    public CardResponse rechargeBalance(RechargeBalanceRequest rechargeBalanceRequest) throws CardException {
        try {
            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(rechargeBalanceRequest.getNumberCard())
            );

            cardValidator.validateNotBlocked(cardEntity);
            cardValidator.validateNotExpired(cardEntity);
            cardValidator.validatePositiveAmount(rechargeBalanceRequest.getBalance());

            cardEntity.setAmount(cardEntity.getAmount().add(rechargeBalanceRequest.getBalance()));
            cardEntity.setUpdatedAt(LocalDateTime.now());
            cardRepository.save(cardEntity);
            return new CardResponse(Constants.CARD_RECHARGE, CardMapper.INSTANCE.toDto(cardEntity));
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_RECHARGE);

        }

    }

    @Override
    public CardResponse getCard(String numberCard) throws CardException {
        try {
            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(numberCard)
            );
            return new CardResponse(Constants.CARD_INFO, CardMapper.INSTANCE.toDto(cardEntity));
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_INFO);
        }

    }

    @Override
    public CardTransactionsResponse getCardTransactions(String numberCard) throws CardException {
        try {
            CardEntity cardEntity = cardValidator.validateCardExists(
                    cardRepository.findByNumberCard(numberCard)
            );

            List<TransactionWithoutCardDTO> transactionDTOList = TransactionMapper.INSTANCE.toDtoWithoutCardList(cardEntity.getTransactions());

            CardDTO cardDTO = CardMapper.INSTANCE.toDto(cardEntity);

            return new CardTransactionsResponse(Constants.CARD_INFO, cardDTO, transactionDTOList);
        } catch (CardException e) {
            logger.info(e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.info(e.getMessage());
            throw new CardException(Constants.CARD_ERROR_INFO);
        }
    }

    private String generateNumber(int prefix) {

        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        sb.append(prefix);
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10)); // genera 0–9
        }

        return sb.toString();
    }

}
