package com.copa.mundial.controller;

import com.copa.mundial.dto.DTOs.*;
import com.copa.mundial.model.Selecao;
import com.copa.mundial.service.SelecaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/selecoes")
@RequiredArgsConstructor
public class SelecaoController {

    private final SelecaoService selecaoService;

    // GET /selecoes — lista todas as seleções
    @GetMapping
    public ResponseEntity<List<Selecao>> listarTodas() {
        return ResponseEntity.ok(selecaoService.listarTodas());
    }

    // POST /selecoes — cadastra nova seleção com validações
    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Selecao selecao) {
        try {
            Selecao salva = selecaoService.cadastrar(selecao);
            return ResponseEntity.status(201).body(salva);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /selecoes/grupo — valor total do plantel por grupo
    @GetMapping("/grupo")
    public ResponseEntity<List<ValorPorGrupoDTO>> valorPorGrupo() {
        return ResponseEntity.ok(selecaoService.valorTotalPorGrupo());
    }

    // GET /selecoes/limites — seleções nos limites mínimo e máximo
    @GetMapping("/limites")
    public ResponseEntity<List<LimiteDTO>> limites() {
        return ResponseEntity.ok(selecaoService.selecoesPorLimites());
    }
}
