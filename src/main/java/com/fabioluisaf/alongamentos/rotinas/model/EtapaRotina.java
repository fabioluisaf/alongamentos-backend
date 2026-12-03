package com.fabioluisaf.alongamentos.rotinas.model;

import java.util.Objects;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;

public record EtapaRotina(AlongamentoDoCatalogo alongamento, Medida medida, int meta, boolean metaPersonalizada) {

	public static EtapaRotina de(ItemRotina item, AlongamentoDoCatalogo alongamento) {
		final var dados = alongamento.dados();
		final var medida = Objects.requireNonNullElse(item.getMedida(), dados.medida());
		final var meta = Objects.requireNonNullElse(item.getMeta(), dados.meta());

		return new EtapaRotina(alongamento, medida, meta, medida != dados.medida() || meta != dados.meta());
	}

	public int segundos() {
		return alongamento.dados().segundosPara(medida, meta);
	}
}
