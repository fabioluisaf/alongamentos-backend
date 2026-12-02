package com.fabioluisaf.alongamentos.rotinas.dto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.fabioluisaf.alongamentos.rotinas.model.RotinaDetalhada;

public record RotinaResponse(UUID id, String nome, int segundos, List<EtapaRotinaResponse> etapas) {

	public static RotinaResponse from(RotinaDetalhada rotina, Set<String> comImagem) {
		return new RotinaResponse(
				rotina.id(),
				rotina.nome(),
				rotina.segundos(),
				rotina.etapas().stream().map(etapa -> EtapaRotinaResponse.from(etapa, comImagem)).toList()
		);
	}
}
