-- ============================================================
-- DADOS INICIAIS - Copa do Mundo
-- ============================================================

-- Seleções
INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES ('Brasil',    'A', 'Grupos', 3, 1, 250.5, 0);

INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES ('Argentina', 'B', 'Grupos', 5, 2, 280.0, 0);

INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES ('França',    'C', 'Grupos', 4, 1, 310.0, 0);

INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES ('Portugal',  'A', 'Grupos', 2, 0, 290.0, 0);

INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES ('Alemanha',  'B', 'Grupos', 1, 2, 270.0, 0);

-- Convocações (aumentam jogadores_disponiveis via trigger de negócio no service)
INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES ('2026-05-01', 26, 1);

INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES ('2026-05-02', 26, 2);

INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES ('2026-05-03', 26, 3);

INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES ('2026-05-04', 26, 4);

INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES ('2026-05-05', 26, 5);

-- Atualiza jogadores disponíveis de acordo com as convocações inseridas
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id = 1;
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id = 2;
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id = 3;
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id = 4;
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id = 5;

-- Partidas (descontam jogadores_disponiveis via lógica de negócio)
INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES ('2026-06-01', 11, 1);

INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES ('2026-06-02', 11, 2);

INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES ('2026-06-03', 11, 3);

INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES ('2026-06-04', 11, 4);

INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES ('2026-06-05', 11, 5);

-- Atualiza jogadores disponíveis descontando partidas
UPDATE selecao SET jogadores_disponiveis = jogadores_disponiveis - 11 WHERE id IN (1,2,3,4,5);

-- ============================================================
-- VIEW vw_copa
-- ============================================================
CREATE OR REPLACE VIEW vw_copa AS
SELECT
    s.id,
    s.nome,
    s.grupo,
    s.fase,
    s.gols_marcados,
    s.gols_sofridos,
    (s.gols_marcados - s.gols_sofridos)            AS saldo_gols,
    s.valor_plantel,
    s.jogadores_disponiveis,
    COALESCE(SUM(c.quantidade), 0)                  AS total_convocados,
    COALESCE(
        (SELECT SUM(p2.quantidade) FROM partida p2 WHERE p2.selecao_id = s.id), 0
    )                                               AS total_escalados,
    s.valor_plantel * COALESCE(SUM(c.quantidade), 0) AS valor_total_plantel
FROM selecao s
LEFT JOIN convocacao c ON c.selecao_id = s.id
GROUP BY s.id, s.nome, s.grupo, s.fase, s.gols_marcados,
         s.gols_sofridos, s.valor_plantel, s.jogadores_disponiveis;
