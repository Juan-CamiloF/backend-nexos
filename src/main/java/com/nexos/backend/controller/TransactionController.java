package com.nexos.backend.controller;

import com.nexos.backend.dto.request.TransactionVoidingRequest;
import com.nexos.backend.dto.request.TransactionPurchaseRequest;
import com.nexos.backend.dto.response.TransactionResponse;
import com.nexos.backend.service.ITransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    private final ITransactionService transactionService;

    public TransactionController(ITransactionService transactionService) {
        this.transactionService = transactionService;
    }

    private final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    @PostMapping(value = "/purchase")
    @Operation(summary = "Realizar una transacción de compra",
            description = "Realizar una transacción y se registra a la tarjeta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transacción de compra realizada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo realizar la transacción de compra")
    })
    public ResponseEntity<TransactionResponse> purchase(@Valid @RequestBody TransactionPurchaseRequest transactionPurchaseRequest) {
        logger.info("Petición para realizar una compra {}", transactionPurchaseRequest);
        TransactionResponse response = transactionService.purchase(transactionPurchaseRequest);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(value = "/{transactionId}")
    @Operation(summary = "Consultar una transacción",
            description = "Consultar una transacción y la tarjeta asociada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transacción de compra realizada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo realizar la transacción de compra")
    })
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long transactionId) {
        logger.info("Petición para obtener una transacción {}", transactionId);
        TransactionResponse response = transactionService.getTransaction(transactionId);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/voiding")
    @Operation(summary = "Anular una transacción",
            description = "Anular una transacción y retorna el valor al saldo de la tarjeta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transacción anulada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo realizar la anulación de la transacción")
    })
    public ResponseEntity<TransactionResponse> getTransaction(@Valid @RequestBody TransactionVoidingRequest transactionVoidingRequest) {
        logger.info("Petición para anular una compra {}", transactionVoidingRequest);
        TransactionResponse response = transactionService.voiding(transactionVoidingRequest);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
