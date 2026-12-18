package com.fabioluisaf.alongamentos.catalogo.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Medida {
  TEMPO(1),
  REPETICOES(3);

  private final int segundosPorUnidade;
}
