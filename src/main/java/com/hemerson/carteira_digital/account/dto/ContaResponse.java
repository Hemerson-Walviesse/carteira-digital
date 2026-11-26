package com.hemerson.carteira_digital.account.dto;

import com.hemerson.carteira_digital.account.domain.StatusConta;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ContaResponse(
        UUID id,
        String agencia,
        String numero,
        BigDecimal saldo,
        StatusConta status,
        OffsetDateTime criadoEm
) {}