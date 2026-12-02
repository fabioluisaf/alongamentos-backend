package com.fabioluisaf.alongamentos.rotinas.model;

import java.util.Objects;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;

public record EtapaRotina(AlongamentoDoCatalogo alongamento, int meta, boolean metaPersonalizada) {

	public static EtapaRotina de(ItemRotina item, AlongamentoDoCatalogo alongamento) {
		final var metaDoCatalogo = alongamento.dados().meta();
		final var meta = Objects.requireNonNullElse(item.getMeta(), metaDoCatalogo);

		return new EtapaRotina(alongamento, meta, meta != metaDoCatalogo);
	}

	public int segundos() {
		return alongamento.dados().segundosPara(meta);
	}
}
