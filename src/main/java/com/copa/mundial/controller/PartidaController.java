package com.copa.mundial.controller;

import com.copa.mundial.dto.DTOs.*;
import com.copa.mundial.model.Partida;
import com.copa.mundial.service.PartidaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/partidas")
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaService partidaService;

    // GET /partidas — lista partidas em ordem decrescente por data
    @GetMapping
    public ResponseEntity<List<Partida>> listarTodas() {
        return ResponseEntity.ok(partidaService.listarTodasOrdemDesc());
    }

    // POST /partidas — registra partida e desconta jogadores disponíveis
    @PostMapping
    public ResponseEntity<?> registrar(@Valid @RequestBody Partida partida) {
        try {
            Partida salva = partidaService.registrar(partida);
            return ResponseEntity.status(201).body(salva);
        } catch (IllegalStateException e) {
            return ResponseEntity.unprocessableEntity().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /partidas/historico?dataInicial=2026-05-01&dataFinal=2026-06-30
    @GetMapping("/historico")
    public ResponseEntity<List<HistoricoDTO>> historico(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal
    ) {
        return ResponseEntity.ok(partidaService.historicoPorPeriodo(dataInicial, dataFinal));
    }

    // GET /partidas/maisescaladas?dataInicial=2026-06-01&dataFinal=2026-06-30
    @GetMapping("/maisescaladas")
    public ResponseEntity<List<MaisEscaladaDTO>> maisEscaladas(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal
    ) {
        return ResponseEntity.ok(partidaService.maisEscaladasNoPeriodo(dataInicial, dataFinal));
    }
}
