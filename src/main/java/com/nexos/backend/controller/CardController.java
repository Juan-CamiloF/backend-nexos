package com.nexos.backend.controller;

import com.nexos.backend.dto.request.UpdateCardStateRequest;
import com.nexos.backend.dto.request.GenerateCardRequest;
import com.nexos.backend.dto.request.RechargeBalanceRequest;
import com.nexos.backend.dto.response.CardResponse;
import com.nexos.backend.dto.response.CardTransactionsResponse;
import com.nexos.backend.service.ICardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.smartcardio.CardException;

@RestController
@RequestMapping("/card")
public class CardController {

    private final ICardService cardService;

    public CardController(ICardService cardService) {
        this.cardService = cardService;
    }

    private final Logger logger = LoggerFactory.getLogger(CardController.class);

    @PostMapping(value = "/number")
    @Operation(summary = "Generar una nueva tarjeta sea crédito o débito",
            description = "Crear una tarjeta nueva apartir del nombre del propietario y el tipo de tarjeta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nueva tarjeta creada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo crear una nueva tarjeta")
    })
    public ResponseEntity<CardResponse> generateCard(@Valid @RequestBody GenerateCardRequest cardRequest) throws CardException {
        logger.info("Petición para crear una tarjeta {}", cardRequest);
        CardResponse response = cardService.generateCard(cardRequest);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/enroll")
    @Operation(summary = "Activar una tarjeta sea crédito o débito",
            description = "Activar una tarjeta apartir del número de tarjeta para poder realizar operaciones")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarjeta activada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo activar la tarjeta")
    })
    public ResponseEntity<CardResponse> activeCard(@Valid @RequestBody UpdateCardStateRequest activateRequest) throws CardException {
        logger.info("Petición para activar una tarjeta {}", activateRequest);
        CardResponse response = cardService.activateCard(activateRequest);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @DeleteMapping(value = "/delete")
    @Operation(summary = "Desactivar una tarjeta sea crédito o débito",
            description = "Desactiva una tarjeta apartir del número de tarjeta para no permitir operaciones")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarjeta desactivada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo desactivar la tarjeta")
    })
    public ResponseEntity<CardResponse> deleteCard(@Valid @RequestBody UpdateCardStateRequest updateCardStateRequest) throws CardException {
        logger.info("Petición para desactivar una tarjeta {}", updateCardStateRequest);
        CardResponse response = cardService.deleteCard(updateCardStateRequest);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/balance")
    @Operation(summary = "Recargar una tarjeta sea crédito o débito con saldo",
            description = "Recargar una tarjeta apartir del número de tarjeta para realizar compras")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarjeta recargada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo realizar la recarga de la tarjeta")
    })
    public ResponseEntity<CardResponse> rechargeBalance(@Valid @RequestBody RechargeBalanceRequest rechargeBalance) throws CardException {
        logger.info("Petición para recargar saldo {}", rechargeBalance);
        CardResponse response = cardService.rechargeBalance(rechargeBalance);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(value = "/balance/{numberCard}")
    @Operation(summary = "Consultar información de la tarjeta sea crédito o débito",
            description = "Consultar una tarjeta apartir del número de tarjeta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarjeta consultada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo consultar la tarjeta")
    })
    public ResponseEntity<CardResponse> getCard(@PathVariable String numberCard) {
        logger.info("Petición para consultar información de una tarjeta {}", numberCard);
        CardResponse response = cardService.getCard(numberCard);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(value = "/transactions/{numberCard}")
    @Operation(summary = "Consultar información de la tarjeta sea crédito o débito y sus transacciones",
            description = "Consultar una tarjeta y sus transacciones apartir del número de tarjeta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarjeta consultada con éxito"),
            @ApiResponse(responseCode = "400", description = "No se pudo consultar la tarjeta")
    })
    public ResponseEntity<CardTransactionsResponse> getCardTransactions(@PathVariable String numberCard) {
        logger.info("Petición para consultar información de la tarjeta y transaciones {}", numberCard);
        CardTransactionsResponse response = cardService.getCardTransactions(numberCard);
        logger.info("{}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
