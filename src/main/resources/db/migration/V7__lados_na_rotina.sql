ALTER TABLE itens_rotinas ADD COLUMN lados VARCHAR(20);

ALTER TABLE itens_rotinas ADD CONSTRAINT ck_itens_rotinas_lados CHECK (lados IN ('COMPLETO', 'UNILATERAL'));

ALTER TABLE itens_rotinas ADD CONSTRAINT ck_itens_rotinas_lados_com_meta CHECK (lados IS NULL OR meta IS NOT NULL);
