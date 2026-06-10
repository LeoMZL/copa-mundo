package com.copa.mundial.controller;

import com.copa.mundial.model.Convocacao;
import com.copa.mundial.service.ConvocacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/convocacoes")
@RequiredArgsConstructor
public class ConvocacaoController {

    private final ConvocacaoService convocacaoService;

    // POST /convocacoes — registra convocação e aumenta jogadores disponíveis
    @PostMapping
    public ResponseEntity<?> registrar(@Valid @RequestBody Convocacao convocacao) {
        try {
            Convocacao salva = convocacaoService.registrar(convocacao);
            return ResponseEntity.status(201).body(salva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /convocacoes — lista todas (útil para debug)
    @GetMapping
    public ResponseEntity<List<Convocacao>> listarTodas() {
        return ResponseEntity.ok(convocacaoService.listarTodas());
    }
}
