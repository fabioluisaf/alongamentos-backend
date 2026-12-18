package com.fabioluisaf.alongamentos.catalogo.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Lados {
  COMPLETO(1),
  UNILATERAL(2);

  private final int execucoes;
}
