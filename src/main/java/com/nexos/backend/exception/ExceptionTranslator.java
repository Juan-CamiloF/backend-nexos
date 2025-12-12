package com.nexos.backend.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.nexos.backend.util.constants.Constants;
import com.nexos.backend.util.enums.ECardType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ExceptionTranslator {

    /**
     * Method for invalid fields
     *
     * @param e {@link org.springframework.web.bind.MethodArgumentNotValidException}
     * @return errors
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        System.out.println(e);
        e.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        return errors;
    }

    /**
     * Method for invalid valued enums
     *
     * @param e {@link org.springframework.http.converter.HttpMessageNotReadableException}
     * @return errors
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Map<String, String> handleInvalidFormatException(HttpMessageNotReadableException e) {
        Map<String, String> error = new HashMap<>();

        Throwable cause = e.getCause();
        if (cause instanceof InvalidFormatException invalidFormat) {

            String fieldName = invalidFormat.getPath().get(0).getFieldName();
            Object invalidValue = invalidFormat.getValue();
            Class<?> targetType = invalidFormat.getTargetType();

            // Si el tipo es un Enum, puedo obtener los valores válidos directamente
            if (targetType.isEnum()) {
                Object[] validValues = targetType.getEnumConstants();

                error.put(fieldName,
                        "Value invalid'" + invalidValue +
                                "'. Allowed values " + Arrays.toString(validValues));
            } else {
                error.put(fieldName, "Invalid value: " + invalidValue);
            }

            return error;
        }

        error.put("error", "Malformed JSON request");
        return error;
    }


    /**
     * Method for Card exceptions
     *
     * @param e {@link CardException}
     * @return badRequestMessage with {@code 400}
     */
    @ExceptionHandler(value = {CardException.class})
    public ResponseEntity<Object> handleCardException(CardException e) {
        BadRequestMessage badRequestMessage =
                new BadRequestMessage(Constants.ERROR,
                        e.getMessage(),
                        HttpStatus.BAD_REQUEST,
                        ZonedDateTime.now(),
                        Constants.URL_CARDS);
        return new ResponseEntity<>(badRequestMessage, HttpStatus.BAD_REQUEST);
    }

    /**
     * Method for Transaction exceptions
     *
     * @param e {@link TransactionException}
     * @return badRequestMessage with {@code 400}
     */
    @ExceptionHandler(value = {TransactionException.class})
    public ResponseEntity<Object> handleTransactionException(TransactionException e) {
        BadRequestMessage badRequestMessage =
                new BadRequestMessage(Constants.ERROR,
                        e.getMessage(),
                        HttpStatus.BAD_REQUEST,
                        ZonedDateTime.now(),
                        Constants.URL_TRANSACTIONS);
        return new ResponseEntity<>(badRequestMessage, HttpStatus.BAD_REQUEST);
    }

}
