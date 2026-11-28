-- Rota Segura - esquema do banco de dados (SQLite)
-- Hierarquia de veículos (Popular/Sedan/SUV): tabela única com a coluna "categoria" como discriminador.

CREATE TABLE IF NOT EXISTS cliente (
    cpf       TEXT PRIMARY KEY CHECK (length(cpf) = 11),
    nome      TEXT NOT NULL,
    telefone  TEXT NOT NULL,
    email     TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS veiculo (
    placa          TEXT PRIMARY KEY,
    categoria      TEXT NOT NULL CHECK (categoria IN ('POPULAR', 'SEDAN', 'SUV')),
    modelo         TEXT NOT NULL,
    ano            INTEGER NOT NULL,
    quilometragem  REAL NOT NULL CHECK (quilometragem >= 0),
    status         TEXT NOT NULL CHECK (status IN ('DISPONIVEL', 'ALUGADO', 'MANUTENCAO'))
);

CREATE TABLE IF NOT EXISTS locacao (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    cpf_cliente        TEXT NOT NULL REFERENCES cliente (cpf),
    placa_veiculo      TEXT NOT NULL REFERENCES veiculo (placa),
    data_inicio        TEXT NOT NULL,
    data_fim_previsto  TEXT NOT NULL,
    data_devolucao     TEXT,
    km_saida           REAL NOT NULL,
    km_chegada         REAL NOT NULL DEFAULT 0,
    valor_diarias      REAL NOT NULL,
    valor_seguro       REAL NOT NULL,
    valor_multa        REAL NOT NULL DEFAULT 0,
    status             TEXT NOT NULL CHECK (status IN ('ABERTA', 'FINALIZADA'))
);

-- Garantia no próprio banco: um veículo nunca tem duas locações abertas ao mesmo tempo.
CREATE UNIQUE INDEX IF NOT EXISTS ux_locacao_aberta_por_veiculo
    ON locacao (placa_veiculo) WHERE status = 'ABERTA';

CREATE INDEX IF NOT EXISTS ix_locacao_cliente ON locacao (cpf_cliente);
