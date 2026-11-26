package com.hemerson.carteira_digital.account.controller;

import com.hemerson.carteira_digital.account.dto.ContaResponse;
import com.hemerson.carteira_digital.account.dto.LancamentoResponse;
import com.hemerson.carteira_digital.account.service.ContaService;
import com.hemerson.carteira_digital.shared.dto.PaginaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contas")
@RequiredArgsConstructor
public class ContaController {

    private final ContaService contaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse abrir(@AuthenticationPrincipal Jwt jwt) {
        return contaService.abrir(usuarioId(jwt));
    }

    @GetMapping("/minhas")
    public List<ContaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return contaService.listarDoUsuario(usuarioId(jwt));
    }

    @GetMapping("/{id}")
    public ContaResponse buscar(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return contaService.buscar(id, usuarioId(jwt));
    }

    @GetMapping("/{id}/extrato")
    public PaginaResponse<LancamentoResponse> extrato(
            @PathVariable UUID id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            @AuthenticationPrincipal Jwt jwt) {
        return contaService.extrato(id, usuarioId(jwt), inicio, fim, pagina, tamanho);
    }

    private UUID usuarioId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}