CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    provedor VARCHAR(50) NOT NULL,
    sujeito VARCHAR(255) NOT NULL,
    nome VARCHAR(255) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuarios_provedor_sujeito UNIQUE (provedor, sujeito)
);

CREATE TABLE alongamentos (
    codigo VARCHAR(60) PRIMARY KEY,
    area VARCHAR(30) NOT NULL,
    posicao INTEGER NOT NULL,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    medida VARCHAR(20) NOT NULL,
    lados VARCHAR(20) NOT NULL,
    meta INTEGER NOT NULL,
    CONSTRAINT ck_alongamentos_medida CHECK (medida IN ('TEMPO', 'REPETICOES')),
    CONSTRAINT ck_alongamentos_lados CHECK (lados IN ('COMPLETO', 'UNILATERAL')),
    CONSTRAINT ck_alongamentos_meta CHECK (meta > 0)
);

CREATE TABLE personalizacoes (
    id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL,
    alongamento_codigo VARCHAR(60) NOT NULL,
    nome VARCHAR(100),
    descricao TEXT,
    medida VARCHAR(20),
    lados VARCHAR(20),
    meta INTEGER,
    CONSTRAINT fk_personalizacoes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_personalizacoes_alongamento FOREIGN KEY (alongamento_codigo) REFERENCES alongamentos (codigo),
    CONSTRAINT uq_personalizacoes_usuario_alongamento UNIQUE (usuario_id, alongamento_codigo),
    CONSTRAINT ck_personalizacoes_medida CHECK (medida IN ('TEMPO', 'REPETICOES')),
    CONSTRAINT ck_personalizacoes_lados CHECK (lados IN ('COMPLETO', 'UNILATERAL')),
    CONSTRAINT ck_personalizacoes_meta CHECK (meta > 0)
);

CREATE TABLE rotinas (
    id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL,
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT fk_rotinas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_rotinas_usuario_id ON rotinas (usuario_id);

CREATE TABLE itens_rotinas (
    rotina_id UUID NOT NULL,
    posicao INTEGER NOT NULL,
    alongamento_codigo VARCHAR(60) NOT NULL,
    meta INTEGER,
    CONSTRAINT pk_itens_rotinas PRIMARY KEY (rotina_id, posicao),
    CONSTRAINT fk_itens_rotinas_rotina FOREIGN KEY (rotina_id) REFERENCES rotinas (id) ON DELETE CASCADE,
    CONSTRAINT fk_itens_rotinas_alongamento FOREIGN KEY (alongamento_codigo) REFERENCES alongamentos (codigo),
    CONSTRAINT ck_itens_rotinas_meta CHECK (meta > 0)
);
