package com.hemerson.carteira_digital.account.service;

import com.hemerson.carteira_digital.account.domain.Conta;
import com.hemerson.carteira_digital.account.domain.Lancamento;
import com.hemerson.carteira_digital.account.domain.TipoLancamento;
import com.hemerson.carteira_digital.account.repository.ContaRepository;
import com.hemerson.carteira_digital.account.repository.LancamentoRepository;
import com.hemerson.carteira_digital.shared.exception.RecursoNaoEncontradoException;
import com.hemerson.carteira_digital.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final BigDecimal LIMITE_DIARIO = new BigDecimal("5000.00");

    private final ContaRepository contaRepository;
    private final LancamentoRepository lancamentoRepository;

    @Transactional(readOnly = true)
    public UUID idDaContaPorNumero(String numero) {
        return contaRepository.findByNumero(numero)
                .map(Conta::getId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta de destino não encontrada"));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void transferir(UUID transacaoId, UUID origemId, UUID usuarioId,
                           UUID destinoId, BigDecimal valor) {

        if (origemId.equals(destinoId)) {
            throw new RegraNegocioException("Não é possível transferir para a mesma conta");
        }

        // 1. a conta de origem é do usuário logado? (proteção contra IDOR)
        contaRepository.findByIdAndUsuarioId(origemId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));

        // 2. trava as duas contas SEMPRE na mesma ordem (evita deadlock)
        UUID primeiroId = origemId.compareTo(destinoId) < 0 ? origemId : destinoId;
        UUID segundoId  = primeiroId.equals(origemId) ? destinoId : origemId;

        Conta primeira = travar(primeiroId);
        Conta segunda  = travar(segundoId);

        Conta origem  = primeira.getId().equals(origemId) ? primeira : segunda;
        Conta destino = (origem == primeira) ? segunda : primeira;

        // 3. regras, já com as contas travadas
        validarLimiteDiario(origem.getId(), valor);

        // 4. movimenta
        origem.debitar(valor);
        destino.creditar(valor);

        // 5. registra no livro-razão (partidas dobradas)
        lancamentoRepository.save(new Lancamento(transacaoId, origem.getId(),
                TipoLancamento.DEBITO, valor, origem.getSaldo()));
        lancamentoRepository.save(new Lancamento(transacaoId, destino.getId(),
                TipoLancamento.CREDITO, valor, destino.getSaldo()));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void depositar(UUID transacaoId, UUID contaId, BigDecimal valor) {
        Conta conta = travar(contaId);
        conta.creditar(valor);
        lancamentoRepository.save(new Lancamento(transacaoId, conta.getId(),
                TipoLancamento.CREDITO, valor, conta.getSaldo()));
    }

    // ---------- auxiliares ----------

    private Conta travar(UUID contaId) {
        return contaRepository.buscarParaAtualizar(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
    }

    private void validarLimiteDiario(UUID contaId, BigDecimal valor) {
        OffsetDateTime inicioDoDia = LocalDate.now(FUSO).atStartOfDay(FUSO).toOffsetDateTime();
        BigDecimal jaDebitadoHoje = lancamentoRepository.somarPorTipoDesde(
                contaId, TipoLancamento.DEBITO, inicioDoDia);

        if (jaDebitadoHoje.add(valor).compareTo(LIMITE_DIARIO) > 0) {
            throw new RegraNegocioException("Limite diário de transferência excedido");
        }
    }
}