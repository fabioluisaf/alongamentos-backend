package com.fabioluisaf.alongamentos.catalogo.model;

import java.util.Objects;

public record DadosAlongamento(
    String nome, String descricao, Medida medida, Lados lados, int meta) {

  public DadosAlongamento {
    Objects.requireNonNull(nome);
    Objects.requireNonNull(descricao);
    Objects.requireNonNull(medida);
    Objects.requireNonNull(lados);

    if (meta <= 0) {
      throw new IllegalArgumentException("A meta deve ser positiva");
    }
  }

  public int segundosPara(Medida medidaDesejada, int metaDesejada) {
    return segundosPara(medidaDesejada, lados, metaDesejada);
  }

  public static int segundosPara(Medida medida, Lados lados, int meta) {
    return meta * medida.getSegundosPorUnidade() * lados.getExecucoes();
  }
}
