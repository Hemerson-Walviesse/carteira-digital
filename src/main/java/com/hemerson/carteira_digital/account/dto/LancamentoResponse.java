package com.hemerson.carteira_digital.account.dto;

import com.hemerson.carteira_digital.account.domain.TipoLancamento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LancamentoResponse(
        UUID id,
        UUID transacaoId,
        TipoLancamento tipo,
        BigDecimal valor,
        BigDecimal saldoApos,
        OffsetDateTime data
) {}