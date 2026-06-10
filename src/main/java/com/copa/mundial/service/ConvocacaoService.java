package com.copa.mundial.service;

import com.copa.mundial.model.Convocacao;
import com.copa.mundial.model.Selecao;
import com.copa.mundial.repository.ConvocacaoRepository;
import com.copa.mundial.repository.SelecaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConvocacaoService {

    private final ConvocacaoRepository convocacaoRepository;
    private final SelecaoRepository selecaoRepository;

    // ── Registrar convocação — aumenta jogadores disponíveis ─────────────────
    @Transactional
    public Convocacao registrar(Convocacao convocacao) {
        Long selecaoId = convocacao.getSelecao().getId();

        Selecao selecao = selecaoRepository.findById(selecaoId)
            .orElseThrow(() -> new RuntimeException("Seleção não encontrada: id=" + selecaoId));

        // Persiste a convocação
        convocacao.setSelecao(selecao);
        Convocacao salva = convocacaoRepository.save(convocacao);

        // Atualiza saldo de jogadores disponíveis
        selecao.setJogadoresDisponiveis(
            selecao.getJogadoresDisponiveis() + convocacao.getQuantidade()
        );
        selecaoRepository.save(selecao);

        return salva;
    }

    public List<Convocacao> listarTodas() {
        return convocacaoRepository.findAll();
    }
}
