UPDATE alongamentos SET posicao = posicao + 2
WHERE posicao > (SELECT posicao FROM alongamentos WHERE codigo = 'circulos-de-bracos');

INSERT INTO alongamentos (codigo, area, posicao, nome, descricao, medida, lados, meta)
SELECT novo.codigo, 'OMBROS', referencia.posicao + novo.ordem, novo.nome, novo.descricao, 'REPETICOES', 'COMPLETO', 10
FROM (SELECT posicao FROM alongamentos WHERE codigo = 'circulos-de-bracos') referencia
CROSS JOIN (VALUES
    (1, 'bastao-por-cima', 'Bastão por cima da cabeça', 'Em pé, segure um bastão ou elástico na frente do quadril, com as mãos bem mais afastadas que os ombros. Com os braços estendidos, leve-o para cima e por cima da cabeça até atrás do corpo, sem arquear a lombar. Volte pelo mesmo caminho. Quanto mais afastadas as mãos, mais fácil.'),
    (2, 'bastao-por-baixo', 'Bastão por baixo, atrás do corpo', 'Em pé, segure um bastão ou elástico atrás do quadril, com as mãos afastadas e as palmas para trás. Com os braços estendidos, leve-o para trás e para cima o máximo que conseguir, sem inclinar o tronco à frente. Desça devagar e repita.')
) AS novo (ordem, codigo, nome, descricao);

UPDATE alongamentos SET posicao = posicao + 1
WHERE posicao > (SELECT posicao FROM alongamentos WHERE codigo = 'sapo');

INSERT INTO alongamentos (codigo, area, posicao, nome, descricao, medida, lados, meta)
SELECT 'meio-sapo', 'VIRILHA', posicao + 1, 'Meio sapo', 'Em quatro apoios, afaste um joelho para o lado como no sapo, com a canela paralela ao corpo e o pé virado para fora. Estenda a outra perna completamente para o lado, com o pé apoiado no chão. Apoie os antebraços e leve o quadril para trás até sentir a parte interna das coxas. Depois troque de lado.', 'TEMPO', 'UNILATERAL', 30
FROM alongamentos WHERE codigo = 'sapo';
