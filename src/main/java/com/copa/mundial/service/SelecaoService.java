package com.copa.mundial.service;

import com.copa.mundial.dto.DTOs.*;
import com.copa.mundial.model.Selecao;
import com.copa.mundial.repository.SelecaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SelecaoService {

    private final SelecaoRepository selecaoRepository;

    // ── Listar todas as seleções ─────────────────────────────────────────────
    public List<Selecao> listarTodas() {
        return selecaoRepository.findAll();
    }

    // ── Buscar seleção por ID ────────────────────────────────────────────────
    public Selecao buscarPorId(Long id) {
        return selecaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Seleção não encontrada: id=" + id));
    }

    // ── Cadastrar nova seleção ───────────────────────────────────────────────
    @Transactional
    public Selecao cadastrar(Selecao selecao) {
        // validações extras além do @Valid
        if (selecao.getValorPlantel() == null || selecao.getValorPlantel() <= 0) {
            throw new IllegalArgumentException("Valor do plantel deve ser maior que zero");
        }
        if (selecao.getGolsMarcados() == null || selecao.getGolsMarcados() < 0) {
            throw new IllegalArgumentException("Gols marcados não podem ser negativos");
        }
        if (selecao.getGrupo() == null || selecao.getGrupo().isBlank()) {
            throw new IllegalArgumentException("Grupo é obrigatório");
        }
        selecao.setJogadoresDisponiveis(0);
        return selecaoRepository.save(selecao);
    }

    // ── Valor total do plantel por grupo ─────────────────────────────────────
    public List<ValorPorGrupoDTO> valorTotalPorGrupo() {
        return selecaoRepository.valorTotalPorGrupo().stream()
            .map(row -> new ValorPorGrupoDTO(
                (String) row[0],
                row[1] != null ? ((Number) row[1]).doubleValue() : 0.0
            ))
            .collect(Collectors.toList());
    }

    // ── Seleções nos limites mínimo (0) e máximo (100 convocados) ───────────
    public List<LimiteDTO> selecoesPorLimites() {
        return selecaoRepository.selecoesPorLimites().stream()
            .map(row -> {
                Selecao s = (Selecao) row[0];
                long totalConvocados = row[1] != null ? ((Number) row[1]).longValue() : 0L;

                String tipo;
                double percentual;

                if (s.getJogadoresDisponiveis() == 0) {
                    tipo = "MINIMO";
                    percentual = 0.0;
                } else {
                    tipo = "MAXIMO";
                    percentual = (totalConvocados / 100.0) * 100.0;
                }

                return new LimiteDTO(
                    s.getId(), s.getNome(), s.getGrupo(),
                    s.getJogadoresDisponiveis(), totalConvocados,
                    tipo, percentual
                );
            })
            .collect(Collectors.toList());
    }
}
