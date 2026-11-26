package com.hemerson.carteira_digital.transaction.service;

import com.hemerson.carteira_digital.account.service.MovimentacaoService;
import com.hemerson.carteira_digital.shared.exception.RegraNegocioException;
import com.hemerson.carteira_digital.transaction.domain.Transacao;
import com.hemerson.carteira_digital.transaction.dto.DepositoRequest;
import com.hemerson.carteira_digital.transaction.dto.TransacaoResponse;
import com.hemerson.carteira_digital.transaction.dto.TransferenciaRequest;
import com.hemerson.carteira_digital.transaction.repository.TransacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final MovimentacaoService movimentacaoService;

    @Transactional
    public TransacaoResponse transferir(UUID usuarioId, String chave, TransferenciaRequest request) {
        String chaveDoUsuario = usuarioId + ":" + chave;
        UUID destinoId = movimentacaoService.idDaContaPorNumero(request.numeroContaDestino());

        // 1. essa chave já foi usada? então devolve o resultado da primeira vez
        Optional<Transacao> existente = transacaoRepository.findByIdempotencyKey(chaveDoUsuario);
        if (existente.isPresent()) {
            Transacao anterior = existente.get();
            if (!anterior.mesmaOperacao(request.contaOrigemId(), destinoId, request.valor())) {
                throw new RegraNegocioException("Idempotency-Key já usada em outra operação");
            }
            return paraResponse(anterior);
        }

        // 2. operação nova
        Transacao transacao = Transacao.transferencia(
                request.contaOrigemId(), destinoId, request.valor(), chaveDoUsuario);
        transacaoRepository.save(transacao);

        movimentacaoService.transferir(transacao.getId(), request.contaOrigemId(),
                usuarioId, destinoId, request.valor());

        transacao.concluir();
        return paraResponse(transacao);
    }

    @Transactional
    public TransacaoResponse depositar(DepositoRequest request) {
        Transacao transacao = Transacao.deposito(request.contaId(), request.valor());
        transacaoRepository.save(transacao);

        movimentacaoService.depositar(transacao.getId(), request.contaId(), request.valor());

        transacao.concluir();
        return paraResponse(transacao);
    }

    private TransacaoResponse paraResponse(Transacao t) {
        return new TransacaoResponse(t.getId(), t.getTipo(), t.getValor(),
                t.getStatus(), t.getCriadoEm());
    }
}