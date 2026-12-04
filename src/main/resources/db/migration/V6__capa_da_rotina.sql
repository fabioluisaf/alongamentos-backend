ALTER TABLE rotinas ADD COLUMN icone VARCHAR(40);
ALTER TABLE rotinas ADD COLUMN capa_versao BIGINT;

CREATE TABLE capas_rotinas (
    rotina_id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL,
    conteudo BYTEA NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    CONSTRAINT fk_capas_rotinas_rotina FOREIGN KEY (rotina_id) REFERENCES rotinas (id) ON DELETE CASCADE
);
