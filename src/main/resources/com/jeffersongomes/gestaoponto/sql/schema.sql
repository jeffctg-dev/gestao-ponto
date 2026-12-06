CREATE TABLE IF NOT EXISTS ausencia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo TEXT NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT NOT NULL,
    funcionario_id INTEGER NOT NULL,
    FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    UNIQUE (funcionario_id, data_inicio)
);

CREATE TABLE IF NOT EXISTS ajuste_ponto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data TEXT NOT NULL,
    hora TEXT NOT NULL,
    operacao TEXT NOT NULL
        CHECK (operacao IN ('INCLUSAO', 'DESCONSIDERACAO')),
    justificativa TEXT NOT NULL,
    funcionario_id INTEGER NOT NULL,
    marcacao_ponto_id INTEGER,

    FOREIGN KEY (funcionario_id)
        REFERENCES funcionario(id),

    FOREIGN KEY (marcacao_ponto_id)
        REFERENCES marcacao_ponto(id),

    CHECK (
        (operacao = 'INCLUSAO' AND marcacao_ponto_id IS NULL)
        OR
        (operacao = 'DESCONSIDERACAO' AND marcacao_ponto_id IS NOT NULL)
    )
);

CREATE TABLE IF NOT EXISTS cargo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS data_especial (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data TEXT NOT NULL UNIQUE,
    descricao TEXT NOT NULL,
    tipo TEXT NOT NULL,
    repetir_anualmente BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS funcao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS funcionario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cpf TEXT NOT NULL UNIQUE,
    nome TEXT NOT NULL,
    data_nascimento TEXT NOT NULL,
    matricula TEXT UNIQUE,
    data_admissao TEXT NOT NULL,
    regime_trabalho TEXT NOT NULL,
    cargo_id INTEGER NOT NULL,
    funcao_id INTEGER,
    id_ponto TEXT NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL,
    FOREIGN KEY (cargo_id) REFERENCES cargo(id),
    FOREIGN KEY (funcao_id) REFERENCES funcao(id)
);

CREATE TABLE IF NOT EXISTS horario_trabalho (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dia_semana TEXT NOT NULL,
    funcionario_id INTEGER NOT NULL,

    FOREIGN KEY (funcionario_id)
        REFERENCES funcionario(id),

    UNIQUE (funcionario_id, dia_semana)
);

CREATE TABLE IF NOT EXISTS marcacao_ponto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ponto TEXT NOT NULL,
    data_hora TEXT NOT NULL,
    UNIQUE (id_ponto, data_hora)
);

CREATE TABLE IF NOT EXISTS periodo_horario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    horario_trabalho_id INTEGER NOT NULL,
    ordem INTEGER NOT NULL,
    entrada TEXT NOT NULL,
    saida TEXT NOT NULL,

    FOREIGN KEY (horario_trabalho_id)
        REFERENCES horario_trabalho(id) ON DELETE CASCADE,

    UNIQUE (horario_trabalho_id, ordem)
);