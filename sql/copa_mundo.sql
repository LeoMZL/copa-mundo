-- ============================================================
--  SISTEMA DE GESTÃO DA COPA DO MUNDO
--  Script SQL - Banco H2 (compatível com MySQL/PostgreSQL)
-- ============================================================

-- ============================================================
-- DER (Diagrama Entidade-Relacionamento) - Descrição textual
--
--  SELECAO (id PK, nome, grupo, fase, gols_marcados,
--           gols_sofridos, valor_plantel, jogadores_disponiveis)
--       |
--       | 1 ────────────────────────── N
--       |
--  CONVOCACAO (id PK, data_convocacao, quantidade,
--              selecao_id FK → SELECAO)
--
--  SELECAO (id PK)
--       |
--       | 1 ────────────────────────── N
--       |
--  PARTIDA (id PK, data_partida, quantidade,
--           selecao_id FK → SELECAO)
--
--  Cardinalidades:
--    SELECAO  (1) ──< (N)  CONVOCACAO
--    SELECAO  (1) ──< (N)  PARTIDA
-- ============================================================


-- ──────────────────────────────────────────────────────────────
-- 1. TABELAS
-- ──────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS selecao (
    id                    BIGINT       AUTO_INCREMENT PRIMARY KEY,
    nome                  VARCHAR(100) NOT NULL,
    grupo                 VARCHAR(10)  NOT NULL,
    fase                  VARCHAR(50),
    gols_marcados         INT          NOT NULL DEFAULT 0,
    gols_sofridos         INT          NOT NULL DEFAULT 0,
    valor_plantel         DECIMAL(10,2) NOT NULL,
    jogadores_disponiveis INT          NOT NULL DEFAULT 0,

    CONSTRAINT chk_valor_plantel  CHECK (valor_plantel > 0),
    CONSTRAINT chk_gols_marcados  CHECK (gols_marcados >= 0),
    CONSTRAINT chk_gols_sofridos  CHECK (gols_sofridos >= 0)
);

CREATE TABLE IF NOT EXISTS convocacao (
    id               BIGINT  AUTO_INCREMENT PRIMARY KEY,
    data_convocacao  DATE    NOT NULL,
    quantidade       INT     NOT NULL,
    selecao_id       BIGINT  NOT NULL,

    CONSTRAINT fk_conv_selecao FOREIGN KEY (selecao_id) REFERENCES selecao(id),
    CONSTRAINT chk_conv_qtd    CHECK (quantidade >= 1)
);

CREATE TABLE IF NOT EXISTS partida (
    id            BIGINT  AUTO_INCREMENT PRIMARY KEY,
    data_partida  DATE    NOT NULL,
    quantidade    INT     NOT NULL,
    selecao_id    BIGINT  NOT NULL,

    CONSTRAINT fk_part_selecao FOREIGN KEY (selecao_id) REFERENCES selecao(id),
    CONSTRAINT chk_part_qtd    CHECK (quantidade >= 1)
);


-- ──────────────────────────────────────────────────────────────
-- 2. DADOS INICIAIS (mínimo 3 por tabela)
-- ──────────────────────────────────────────────────────────────

INSERT INTO selecao (nome, grupo, fase, gols_marcados, gols_sofridos, valor_plantel, jogadores_disponiveis)
VALUES
    ('Brasil',    'A', 'Grupos', 3, 1, 250.50, 0),
    ('Argentina', 'B', 'Grupos', 5, 2, 280.00, 0),
    ('França',    'C', 'Grupos', 4, 1, 310.00, 0),
    ('Portugal',  'A', 'Grupos', 2, 0, 290.00, 0),
    ('Alemanha',  'B', 'Grupos', 1, 2, 270.00, 0);

INSERT INTO convocacao (data_convocacao, quantidade, selecao_id)
VALUES
    ('2026-05-01', 26, 1),   -- Brasil
    ('2026-05-02', 26, 2),   -- Argentina
    ('2026-05-03', 26, 3),   -- França
    ('2026-05-04', 26, 4),   -- Portugal
    ('2026-05-05', 26, 5);   -- Alemanha

-- Atualiza saldo de jogadores disponíveis após convocações
UPDATE selecao SET jogadores_disponiveis = 26 WHERE id IN (1, 2, 3, 4, 5);

INSERT INTO partida (data_partida, quantidade, selecao_id)
VALUES
    ('2026-06-01', 11, 1),   -- Brasil escalou 11
    ('2026-06-02', 11, 2),   -- Argentina escalou 11
    ('2026-06-03', 11, 3),   -- França escalou 11
    ('2026-06-04', 11, 4),   -- Portugal escalou 11
    ('2026-06-05', 11, 5);   -- Alemanha escalou 11

-- Desconta jogadores disponíveis após partidas
UPDATE selecao SET jogadores_disponiveis = jogadores_disponiveis - 11
WHERE id IN (1, 2, 3, 4, 5);


-- ──────────────────────────────────────────────────────────────
-- 3. VIEW vw_copa
--    Calcula saldo de gols e valor total do plantel por seleção
-- ──────────────────────────────────────────────────────────────

CREATE OR REPLACE VIEW vw_copa AS
SELECT
    s.id,
    s.nome,
    s.grupo,
    s.fase,
    s.gols_marcados,
    s.gols_sofridos,
    (s.gols_marcados - s.gols_sofridos)                     AS saldo_gols,
    s.valor_plantel,
    s.jogadores_disponiveis,
    COALESCE(SUM(c.quantidade), 0)                          AS total_convocados,
    COALESCE(
        (SELECT SUM(p.quantidade) FROM partida p WHERE p.selecao_id = s.id), 0
    )                                                       AS total_escalados,
    s.valor_plantel * COALESCE(SUM(c.quantidade), 0)        AS valor_total_plantel
FROM selecao s
LEFT JOIN convocacao c ON c.selecao_id = s.id
GROUP BY s.id, s.nome, s.grupo, s.fase,
         s.gols_marcados, s.gols_sofridos,
         s.valor_plantel, s.jogadores_disponiveis;


-- ──────────────────────────────────────────────────────────────
-- 4. CONSULTA DA VIEW
-- ──────────────────────────────────────────────────────────────

-- Verificar todos os dados consolidados:
-- SELECT * FROM vw_copa ORDER BY grupo, nome;
