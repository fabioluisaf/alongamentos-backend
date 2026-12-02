package com.fabioluisaf.alongamentos.catalogo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PersonalizacaoTest {

	private static final DadosAlongamento BASE =
			new DadosAlongamento("Pombo", "Descrição original", Medida.TEMPO, Lados.UNILATERAL, 30);

	@Test
	void guardaSoOsCamposQueMudaram() {
		final var personalizacao = new Personalizacao("pombo");

		personalizacao.definir(BASE, new DadosAlongamento("Pombo", "Minha descrição", Medida.TEMPO, Lados.UNILATERAL, 45));

		assertNull(personalizacao.getNome());
		assertEquals("Minha descrição", personalizacao.getDescricao());
		assertNull(personalizacao.getMedida());
		assertNull(personalizacao.getLados());
		assertEquals(45, personalizacao.getMeta());
		assertFalse(personalizacao.vazia());
	}

	@Test
	void ficaVaziaQuandoVoltaAoQueEstaNoCatalogo() {
		final var personalizacao = new Personalizacao("pombo");

		personalizacao.definir(BASE, new DadosAlongamento("Outro", "Outra", Medida.REPETICOES, Lados.COMPLETO, 10));
		personalizacao.definir(BASE, BASE);

		assertTrue(personalizacao.vazia());
	}

	@Test
	void aplicaPorCimaDaBaseSoOQueFoiPersonalizado() {
		final var personalizacao = new Personalizacao("pombo");

		personalizacao.definir(BASE, new DadosAlongamento("Pombo", "Descrição original", Medida.TEMPO, Lados.COMPLETO, 30));

		assertEquals(new DadosAlongamento("Pombo", "Descrição original", Medida.TEMPO, Lados.COMPLETO, 30),
				personalizacao.aplicarEm(BASE));
		assertEquals(new DadosAlongamento("Pombo", "Nova base", Medida.TEMPO, Lados.COMPLETO, 60),
				personalizacao.aplicarEm(new DadosAlongamento("Pombo", "Nova base", Medida.TEMPO, Lados.UNILATERAL, 60)));
	}

	@Test
	void contaOsSegundosSoNosDeTempoEDobraNosUnilaterais() {
		assertEquals(60, BASE.segundosPara(30));
		assertEquals(30, new DadosAlongamento("Borboleta", "x", Medida.TEMPO, Lados.COMPLETO, 30).segundosPara(30));
		assertEquals(0, new DadosAlongamento("Círculos", "x", Medida.REPETICOES, Lados.COMPLETO, 10).segundosPara(10));
	}

	@Test
	void recusaMetaQueNaoEhPositiva() {
		assertThrows(IllegalArgumentException.class,
				() -> new DadosAlongamento("Pombo", "x", Medida.TEMPO, Lados.COMPLETO, 0));
	}
}
