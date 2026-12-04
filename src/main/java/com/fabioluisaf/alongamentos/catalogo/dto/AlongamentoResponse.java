package com.fabioluisaf.alongamentos.catalogo.dto;

import java.util.Set;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;

public record AlongamentoResponse(
	String codigo,
	AreaCorporal area,
	String nome,
	String descricao,
	Medida medida,
	Lados lados,
	int meta,
	boolean personalizado,
	boolean imagem,
	Long fotoVersao
) {
	public static AlongamentoResponse from(AlongamentoDoCatalogo alongamento, Set<String> comImagem) {
		final var dados = alongamento.dados();

		return new AlongamentoResponse(
				alongamento.codigo(),
				alongamento.area(),
				dados.nome(),
				dados.descricao(),
				dados.medida(),
				dados.lados(),
				dados.meta(),
				alongamento.personalizado(),
				alongamento.fotoVersao() != null || comImagem.contains(alongamento.codigo()),
				alongamento.fotoVersao()
		);
	}
}
