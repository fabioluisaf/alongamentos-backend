package com.fabioluisaf.alongamentos.rotinas.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;

public record RotinaDetalhada(UUID id, String nome, String icone, Long capaVersao, List<EtapaRotina> etapas) {

	public static RotinaDetalhada de(Rotina rotina, Map<String, AlongamentoDoCatalogo> catalogo) {
		final var etapas = rotina.getItens().stream()
				.map(item -> EtapaRotina.de(item, Objects.requireNonNull(catalogo.get(item.getAlongamentoCodigo()))))
				.toList();

		return new RotinaDetalhada(
				rotina.getId(), rotina.getNome(), rotina.getIcone(), rotina.getCapaVersao(), etapas);
	}

	public int segundos() {
		return etapas.stream().mapToInt(EtapaRotina::segundos).sum();
	}
}
