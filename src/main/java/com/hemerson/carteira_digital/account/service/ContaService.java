package com.hemerson.carteira_digital.account.service;

import com.hemerson.carteira_digital.account.domain.Conta;
import com.hemerson.carteira_digital.account.domain.Lancamento;
import com.hemerson.carteira_digital.account.dto.ContaResponse;
import com.hemerson.carteira_digital.account.dto.LancamentoResponse;
import com.hemerson.carteira_digital.account.repository.ContaRepository;
import com.hemerson.carteira_digital.account.repository.LancamentoRepository;
import com.hemerson.carteira_digital.shared.dto.PaginaResponse;
import com.hemerson.carteira_digital.shared.exception.ConflitoException;
import com.hemerson.carteira_digital.shared.exception.RecursoNaoEncontradoException;
import com.hemerson.carteira_digital.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContaService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final int PERIODO_MAXIMO_DIAS = 90;
    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    private final ContaRepository contaRepository;
    private final LancamentoRepository lancamentoRepository;

    @Transactional
    public ContaResponse abrir(UUID usuarioId) {
        if (contaRepository.existsByUsuarioId(usuarioId)) {
            throw new ConflitoException("Usuário já possui uma conta");
        }
        Conta conta = new Conta(usuarioId, gerarNumeroUnico());
        contaRepository.save(conta);
        return paraResponse(conta);
    }

    @Transactional(readOnly = true)
    public List<ContaResponse> listarDoUsuario(UUID usuarioId) {
        return contaRepository.findByUsuarioId(usuarioId).stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContaResponse buscar(UUID contaId, UUID usuarioId) {
        return paraResponse(buscarDoDono(contaId, usuarioId));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<LancamentoResponse> extrato(UUID contaId, UUID usuarioId,
                                                      LocalDate inicio, LocalDate fim,
                                                      int pagina, int tamanho) {
        buscarDoDono(contaId, usuarioId); // garante que a conta é do usuário

        LocalDate dataFim = (fim != null) ? fim : LocalDate.now(FUSO);
        LocalDate dataInicio = (inicio != null) ? inicio : dataFim.minusDays(30);

        if (dataInicio.isAfter(dataFim)) {
            throw new RegraNegocioException("A data inicial não pode ser depois da final");
        }
        if (ChronoUnit.DAYS.between(dataInicio, dataFim) > PERIODO_MAXIMO_DIAS) {
            throw new RegraNegocioException("O período máximo do extrato é de " + PERIODO_MAXIMO_DIAS + " dias");
        }

        OffsetDateTime de = dataInicio.atStartOfDay(FUSO).toOffsetDateTime();
        OffsetDateTime ate = dataFim.plusDays(1).atStartOfDay(FUSO).toOffsetDateTime(); // exclusivo

        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO_PAGINA);
        var page = lancamentoRepository.buscarExtrato(contaId, de, ate,
                PageRequest.of(Math.max(pagina, 0), tamanhoSeguro));

        return PaginaResponse.de(page, this::paraResponse);
    }

    // ---------- auxiliares ----------

    private Conta buscarDoDono(UUID contaId, UUID usuarioId) {
        return contaRepository.findByIdAndUsuarioId(contaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
    }

    private String gerarNumeroUnico() {
        String numero;
        do {
            numero = String.format("%08d", RANDOM.nextInt(100_000_000));
        } while (contaRepository.existsByNumero(numero));
        return numero;
    }

    private ContaResponse paraResponse(Conta conta) {
        return new ContaResponse(conta.getId(), conta.getAgencia(), conta.getNumero(),
                conta.getSaldo(), conta.getStatus(), conta.getCriadoEm());
    }

    private LancamentoResponse paraResponse(Lancamento l) {
        return new LancamentoResponse(l.getId(), l.getTransacaoId(), l.getTipo(),
                l.getValor(), l.getSaldoApos(), l.getCriadoEm());
    }
}