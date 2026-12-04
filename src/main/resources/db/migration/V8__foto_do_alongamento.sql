ALTER TABLE personalizacoes ADD COLUMN foto_versao BIGINT;

CREATE TABLE fotos_alongamentos (
    personalizacao_id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL,
    conteudo BYTEA NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    CONSTRAINT fk_fotos_alongamentos_personalizacao FOREIGN KEY (personalizacao_id) REFERENCES personalizacoes (id) ON DELETE CASCADE
);
