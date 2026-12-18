package com.fabioluisaf.alongamentos.rotinas.model;

import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import java.util.Objects;

public record EtapaRotina(
    AlongamentoDoCatalogo alongamento,
    Medida medida,
    Lados lados,
    int meta,
    boolean metaPersonalizada) {

  public static EtapaRotina de(ItemRotina item, AlongamentoDoCatalogo alongamento) {
    final var dados = alongamento.dados();
    final var medida = Objects.requireNonNullElse(item.getMedida(), dados.medida());
    final var lados = Objects.requireNonNullElse(item.getLados(), dados.lados());
    final var meta = Objects.requireNonNullElse(item.getMeta(), dados.meta());

    final var personalizada =
        medida != dados.medida() || lados != dados.lados() || meta != dados.meta();

    return new EtapaRotina(alongamento, medida, lados, meta, personalizada);
  }

  public int segundos() {
    return DadosAlongamento.segundosPara(medida, lados, meta);
  }
}
