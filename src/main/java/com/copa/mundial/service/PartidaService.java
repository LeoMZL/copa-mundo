package com.copa.mundial.service;

import com.copa.mundial.dto.DTOs.*;
import com.copa.mundial.model.Partida;
import com.copa.mundial.model.Selecao;
import com.copa.mundial.repository.ConvocacaoRepository;
import com.copa.mundial.repository.PartidaRepository;
import com.copa.mundial.repository.SelecaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartidaService {

    private final PartidaRepository partidaRepository;
    private final SelecaoRepository selecaoRepository;
    private final ConvocacaoRepository convocacaoRepository;

    // ── Listar partidas em ordem decrescente por data ────────────────────────
    public List<Partida> listarTodasOrdemDesc() {
        return partidaRepository.findAllOrderByDataDesc();
    }

    // ── Registrar partida — desconta jogadores disponíveis ───────────────────
    @Transactional
    public Partida registrar(Partida partida) {
        Long selecaoId = partida.getSelecao().getId();

        Selecao selecao = selecaoRepository.findById(selecaoId)
            .orElseThrow(() -> new RuntimeException("Seleção não encontrada: id=" + selecaoId));

        // Validação de quantidade disponível
        if (selecao.getJogadoresDisponiveis() < partida.getQuantidade()) {
            throw new IllegalStateException(
                "Jogadores insuficientes. Disponíveis: " + selecao.getJogadoresDisponiveis()
                + " | Solicitados: " + partida.getQuantidade()
            );
        }

        partida.setSelecao(selecao);
        Partida salva = partidaRepository.save(partida);

        // Desconta jogadores disponíveis
        selecao.setJogadoresDisponiveis(
            selecao.getJogadoresDisponiveis() - partida.getQuantidade()
        );
        selecaoRepository.save(selecao);

        return salva;
    }

    // ── Histórico de convocações e partidas no período (7 campos) ───────────
    public List<HistoricoDTO> historicoPorPeriodo(LocalDate inicio, LocalDate fim) {
        // Dados de convocações no período
        Map<Long, Object[]> mapConv = new HashMap<>();
        convocacaoRepository.resumoPorSelecaoNoPeriodo(inicio, fim)
            .forEach(r -> mapConv.put(((Number) r[0]).longValue(), r));

        // Dados de partidas no período
        Map<Long, Object[]> mapPart = new HashMap<>();
        partidaRepository.resumoPorSelecaoNoPeriodo(inicio, fim)
            .forEach(r -> mapPart.put(((Number) r[0]).longValue(), r));

        // Unifica seleções presentes em qualquer um dos mapas
        Set<Long> ids = new HashSet<>();
        ids.addAll(mapConv.keySet());
        ids.addAll(mapPart.keySet());

        List<HistoricoDTO> resultado = new ArrayList<>();

        for (Long id : ids) {
            Selecao s = selecaoRepository.findById(id).orElse(null);
            if (s == null) continue;

            Object[] conv  = mapConv.getOrDefault(id, new Object[]{id, 0L, 0.0});
            Object[] part  = mapPart.getOrDefault(id, new Object[]{id, 0L, 0.0});

            long totalConv  = conv[1] != null ? ((Number) conv[1]).longValue() : 0L;
            long totalPart  = part[1] != null ? ((Number) part[1]).longValue() : 0L;
            double valConv  = conv[2] != null ? ((Number) conv[2]).doubleValue() : 0.0;
            double valPart  = part[2] != null ? ((Number) part[2]).doubleValue() : 0.0;

            resultado.add(new HistoricoDTO(
                s.getNome(),                    // 1
                s.getGrupo(),                   // 2
                totalConv,                      // 3
                totalPart,                      // 4
                totalConv - totalPart,          // 5
                valConv,                        // 6
                valPart                         // 7
            ));
        }

        resultado.sort(Comparator.comparing(HistoricoDTO::getNomeSelecao));
        return resultado;
    }

    // ── Seleções com mais escalados no período (3 campos) ───────────────────
    public List<MaisEscaladaDTO> maisEscaladasNoPeriodo(LocalDate inicio, LocalDate fim) {
        return partidaRepository.maisEscaladasNoPeriodo(inicio, fim).stream()
            .map(row -> new MaisEscaladaDTO(
                (String) row[0],
                row[1] != null ? ((Number) row[1]).longValue() : 0L,
                row[2] != null ? ((Number) row[2]).doubleValue() : 0.0
            ))
            .collect(Collectors.toList());
    }
}
