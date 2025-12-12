package com.nexos.backend.service.validator;

import com.nexos.backend.entity.TransactionEntity;
import com.nexos.backend.exception.TransactionException;
import com.nexos.backend.util.constants.Constants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class TransactionValidator {

    public TransactionEntity validateTransactionExists(Optional<TransactionEntity> entity) {
        if (entity.isEmpty()) {
            throw new TransactionException(Constants.TRANSACTION_NOT_FOUND);
        }
        return entity.get();
    }

    public void validateNotNegative(BigDecimal card, BigDecimal transaction) {
        if (transaction.compareTo(card) > 0) {
            throw new TransactionException(Constants.TRANSACTION_ERROR_AMOUNT);
        }
    }

    public void validateDateCancelOperation(LocalDateTime date) {
        if (date.plusHours(24).isBefore(LocalDateTime.now())) {
            throw new TransactionException(Constants.TRANSACTION_DATE_ANULATION);
        }
    }

    public void validateStateVoiding(TransactionEntity transactionEntity) {
        if (transactionEntity.isAnnulled()) {
            throw new TransactionException(Constants.TRANSACTION_ALREADY_ANNULLED);
        }
    }
}
