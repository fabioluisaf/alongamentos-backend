package com.fabioluisaf.alongamentos.catalogo.model;

import java.util.Optional;

public record AlongamentoDoCatalogo(
    String codigo,
    AreaCorporal area,
    DadosAlongamento dados,
    boolean personalizado,
    Long fotoVersao) {

  public static AlongamentoDoCatalogo de(
      Alongamento base, Optional<Personalizacao> personalizacao) {
    final var dados =
        personalizacao.map(valor -> valor.aplicarEm(base.dados())).orElseGet(base::dados);
    final var fotoVersao = personalizacao.map(Personalizacao::getFotoVersao).orElse(null);

    return new AlongamentoDoCatalogo(
        base.getCodigo(), base.getArea(), dados, personalizacao.isPresent(), fotoVersao);
  }
}
