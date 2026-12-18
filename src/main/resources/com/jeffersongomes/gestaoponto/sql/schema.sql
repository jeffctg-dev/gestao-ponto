CREATE TABLE IF NOT EXISTS cargo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS funcao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS funcionario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cpf TEXT NOT NULL UNIQUE,
    nome TEXT NOT NULL,
    nome_social TEXT,
    data_nascimento TEXT NOT NULL,
    id_ponto TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS vinculo_cargo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    funcionario_id INTEGER NOT NULL,
    matricula TEXT,
    regime_contratacao TEXT NOT NULL,
    cargo_id INTEGER NOT NULL,
    data_entrada TEXT NOT NULL,
    data_saida TEXT,

    FOREIGN KEY (funcionario_id)
        REFERENCES funcionario(id),

    FOREIGN KEY (cargo_id)
        REFERENCES cargo(id),

    CHECK (
        data_saida IS NULL
        OR data_saida >= data_entrada
    )
);

CREATE TABLE IF NOT EXISTS vinculo_funcao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    vinculo_cargo_id INTEGER NOT NULL,
    funcao_id INTEGER NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT,

    FOREIGN KEY (vinculo_cargo_id)
        REFERENCES vinculo_cargo(id),

    FOREIGN KEY (funcao_id)
        REFERENCES funcao(id),

    CHECK (
        data_fim IS NULL
        OR data_fim >= data_inicio
    )
);


CREATE TABLE IF NOT EXISTS jornada_trabalho (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    funcionario_id INTEGER NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT,
    quantidade_dias_ciclo INTEGER,
    data_inicio_ciclo TEXT,

    FOREIGN KEY (funcionario_id)
        REFERENCES funcionario(id),

    CHECK (
        (quantidade_dias_ciclo IS NULL AND data_inicio_ciclo IS NULL)
        OR
        (quantidade_dias_ciclo > 0 AND data_inicio_ciclo IS NOT NULL)
    ),

    CHECK (data_fim IS NULL OR data_fim >= data_inicio)
);

CREATE TABLE IF NOT EXISTS horario_trabalho (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    jornada_trabalho_id INTEGER NOT NULL,
    dia_semana INTEGER,
    dia_ciclo INTEGER,

    FOREIGN KEY (jornada_trabalho_id)
        REFERENCES jornada_trabalho(id) ON DELETE CASCADE,

    CHECK (
        (dia_semana BETWEEN 1 AND 7 AND dia_ciclo IS NULL)
        OR
        (dia_semana IS NULL AND dia_ciclo > 0)
    ),

    UNIQUE (jornada_trabalho_id, dia_semana),
    UNIQUE (jornada_trabalho_id, dia_ciclo)
);

CREATE TABLE IF NOT EXISTS periodo_horario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    horario_trabalho_id INTEGER NOT NULL,
    ordem INTEGER NOT NULL,
    entrada TEXT NOT NULL,
    saida TEXT NOT NULL,

    FOREIGN KEY (horario_trabalho_id)
        REFERENCES horario_trabalho(id) ON DELETE CASCADE,

    CHECK (ordem > 0),
    CHECK (entrada <> saida),

    UNIQUE (horario_trabalho_id, ordem)
);


CREATE TABLE IF NOT EXISTS data_especial (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data TEXT NOT NULL UNIQUE,
    descricao TEXT NOT NULL,
    tipo TEXT NOT NULL,
    repetir_anualmente BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS marcacao_ponto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_ponto TEXT NOT NULL,
    data_hora TEXT NOT NULL,
    UNIQUE (id_ponto, data_hora)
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

CREATE TABLE IF NOT EXISTS ausencia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo TEXT NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT NOT NULL,
    funcionario_id INTEGER NOT NULL,
    FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    UNIQUE (funcionario_id, data_inicio),

    CHECK (data_fim >= data_inicio)
);

CREATE TABLE IF NOT EXISTS folha_ponto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    funcionario_id INTEGER NOT NULL,

    nome_funcionario TEXT NOT NULL,
    nome_social TEXT,
    cargo_atual TEXT NOT NULL,
    data_entrada_cargo TEXT NOT NULL,
    data_saida_cargo TEXT,
    funcao_atual TEXT,

    competencia TEXT NOT NULL
        CHECK (
            competencia GLOB
            '[0-9][0-9][0-9][0-9]-[0-9][0-9]'
            AND substr(competencia, 6, 2) BETWEEN '01' AND '12'
        ),

    dados_diarios TEXT NOT NULL,

    total_horas_previstas INTEGER DEFAULT 0
        CHECK (total_horas_previstas >= 0),

    total_horas_trabalhadas INTEGER DEFAULT 0
        CHECK (total_horas_trabalhadas >= 0),

    total_horas_excedentes INTEGER DEFAULT 0
        CHECK (total_horas_excedentes >= 0),

    total_horas_devidas INTEGER DEFAULT 0
        CHECK (total_horas_devidas >= 0),

    total_horas_abonadas INTEGER DEFAULT 0
        CHECK (total_horas_abonadas >= 0),

    FOREIGN KEY (funcionario_id)
        REFERENCES funcionario(id)
        ON DELETE RESTRICT,

    UNIQUE (funcionario_id, competencia)
);

CREATE TABLE IF NOT EXISTS fechamento_ponto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,

    folha_ponto_id INTEGER NOT NULL UNIQUE,
    data_fechamento TEXT NOT NULL,

    FOREIGN KEY (folha_ponto_id)
        REFERENCES folha_ponto(id)
        ON DELETE RESTRICT
);