package com.fabioluisaf.alongamentos.rotinas.dto;

import java.util.Set;

import com.fabioluisaf.alongamentos.catalogo.dto.AlongamentoResponse;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.rotinas.model.EtapaRotina;

public record EtapaRotinaResponse(
		AlongamentoResponse alongamento, Medida medida, int meta, boolean metaPersonalizada) {

	public static EtapaRotinaResponse from(EtapaRotina etapa, Set<String> comImagem) {
		return new EtapaRotinaResponse(
				AlongamentoResponse.from(etapa.alongamento(), comImagem),
				etapa.medida(),
				etapa.meta(),
				etapa.metaPersonalizada());
	}
}
