package com.hemerson.carteira_digital.transaction.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaRequest(

        @NotNull(message = "Conta de origem é obrigatória")
        UUID contaOrigemId,

        @NotBlank(message = "Número da conta de destino é obrigatório")
        @Pattern(regexp = "\\d{8}", message = "Número da conta deve ter 8 dígitos")
        String numeroContaDestino,

        @NotNull(message = "Valor é obrigatório")
        @Positive(message = "Valor deve ser positivo")
        @Digits(integer = 17, fraction = 2, message = "Valor deve ter no máximo 2 casas decimais")
        @DecimalMax(value = "1000000.00", message = "Valor máximo por transferência é R$ 1.000.000,00")
        BigDecimal valor
) {}