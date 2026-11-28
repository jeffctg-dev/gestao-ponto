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