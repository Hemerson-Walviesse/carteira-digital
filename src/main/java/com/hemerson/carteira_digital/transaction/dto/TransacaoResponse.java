package com.hemerson.carteira_digital.transaction.dto;

import com.hemerson.carteira_digital.transaction.domain.StatusTransacao;
import com.hemerson.carteira_digital.transaction.domain.TipoTransacao;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransacaoResponse(
        UUID id,
        TipoTransacao tipo,
        BigDecimal valor,
        StatusTransacao status,
        OffsetDateTime criadoEm
) {}