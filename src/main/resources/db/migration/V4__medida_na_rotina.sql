ALTER TABLE itens_rotinas ADD COLUMN medida VARCHAR(20);

ALTER TABLE itens_rotinas ADD CONSTRAINT ck_itens_rotinas_medida CHECK (medida IN ('TEMPO', 'REPETICOES'));

ALTER TABLE itens_rotinas ADD CONSTRAINT ck_itens_rotinas_medida_com_meta CHECK (medida IS NULL OR meta IS NOT NULL);
