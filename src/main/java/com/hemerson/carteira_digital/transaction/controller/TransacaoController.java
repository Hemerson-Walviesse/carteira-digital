package com.hemerson.carteira_digital.transaction.controller;

import com.hemerson.carteira_digital.transaction.dto.DepositoRequest;
import com.hemerson.carteira_digital.transaction.dto.TransacaoResponse;
import com.hemerson.carteira_digital.transaction.dto.TransferenciaRequest;
import com.hemerson.carteira_digital.transaction.service.TransacaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TransacaoController {

    private final TransacaoService transacaoService;

    @PostMapping("/transferencias")
    @ResponseStatus(HttpStatus.CREATED)
    public TransacaoResponse transferir(
            @RequestHeader("Idempotency-Key") @Size(min = 8, max = 40) String chave,
            @RequestBody @Valid TransferenciaRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return transacaoService.transferir(UUID.fromString(jwt.getSubject()), chave, request);
    }

    @PostMapping("/depositos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TransacaoResponse depositar(@RequestBody @Valid DepositoRequest request) {
        return transacaoService.depositar(request);
    }
}