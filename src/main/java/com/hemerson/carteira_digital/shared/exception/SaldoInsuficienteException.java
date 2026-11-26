package com.hemerson.carteira_digital.shared.exception;

public class SaldoInsuficienteException extends RegraNegocioException {
    public SaldoInsuficienteException() {
        super("Saldo insuficiente");
    }
}