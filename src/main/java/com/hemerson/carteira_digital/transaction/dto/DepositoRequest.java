package com.hemerson.carteira_digital.transaction.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositoRequest(
        @NotNull UUID contaId,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal valor
) {}