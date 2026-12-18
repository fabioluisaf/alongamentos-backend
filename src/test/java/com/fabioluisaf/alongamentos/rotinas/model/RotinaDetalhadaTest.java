package com.fabioluisaf.alongamentos.rotinas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RotinaDetalhadaTest {

  private static final Map<String, AlongamentoDoCatalogo> CATALOGO =
      Map.of(
          "pombo", alongamento("pombo", Medida.TEMPO, Lados.UNILATERAL, 30),
          "borboleta", alongamento("borboleta", Medida.TEMPO, Lados.COMPLETO, 30),
          "circulos", alongamento("circulos", Medida.REPETICOES, Lados.COMPLETO, 10));

  private static AlongamentoDoCatalogo alongamento(
      String codigo, Medida medida, Lados lados, int meta) {
    return new AlongamentoDoCatalogo(
        codigo,
        AreaCorporal.GLUTEOS,
        new DadosAlongamento(codigo, "x", medida, lados, meta),
        false,
        null);
  }

  @Test
  void usaAMetaDaRotinaQuandoTrocadaEADoCatalogoNosDemais() {
    final var rotina = new Rotina();

    rotina.renomear("Noite");
    rotina.substituirItens(
        List.of(
            new ItemRotina("pombo", 45),
            new ItemRotina("borboleta", null),
            new ItemRotina("circulos", 10)));

    final var detalhada = RotinaDetalhada.de(rotina, CATALOGO);

    assertEquals(List.of(45, 30, 10), detalhada.etapas().stream().map(EtapaRotina::meta).toList());
    assertTrue(detalhada.etapas().getFirst().metaPersonalizada());
    assertFalse(detalhada.etapas().get(1).metaPersonalizada());
    assertFalse(detalhada.etapas().get(2).metaPersonalizada());
    assertEquals(45 * 2 + 30 + 10 * 3, detalhada.segundos());
  }

  @Test
  void usaAMedidaDaRotinaNaMetaENoTempoEstimado() {
    final var rotina = new Rotina();

    rotina.renomear("Mobilidade");
    rotina.substituirItens(
        List.of(
            new ItemRotina("pombo", 8, Medida.REPETICOES),
            new ItemRotina("circulos", 20, Medida.TEMPO),
            new ItemRotina("borboleta", 30, Medida.TEMPO)));

    final var etapas = RotinaDetalhada.de(rotina, CATALOGO).etapas();

    assertEquals(
        List.of(Medida.REPETICOES, Medida.TEMPO, Medida.TEMPO),
        etapas.stream().map(EtapaRotina::medida).toList());
    assertEquals(
        List.of(true, true, false), etapas.stream().map(EtapaRotina::metaPersonalizada).toList());
    assertEquals(8 * 3 * 2 + 20 + 30, RotinaDetalhada.de(rotina, CATALOGO).segundos());
  }

  @Test
  void usaOsLadosDaRotinaNaMetaENoTempoEstimado() {
    final var rotina = new Rotina();

    rotina.renomear("Lados");
    rotina.substituirItens(
        List.of(
            new ItemRotina("pombo", 30, Medida.TEMPO, Lados.COMPLETO),
            new ItemRotina("borboleta", 30, Medida.TEMPO, Lados.UNILATERAL)));

    final var detalhada = RotinaDetalhada.de(rotina, CATALOGO);

    assertEquals(
        List.of(Lados.COMPLETO, Lados.UNILATERAL),
        detalhada.etapas().stream().map(EtapaRotina::lados).toList());
    assertEquals(
        List.of(true, true),
        detalhada.etapas().stream().map(EtapaRotina::metaPersonalizada).toList());
    assertEquals(30 + 30 * 2, detalhada.segundos());
  }
}
