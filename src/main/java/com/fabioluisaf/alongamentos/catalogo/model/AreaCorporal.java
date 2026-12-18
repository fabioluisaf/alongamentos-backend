package com.fabioluisaf.alongamentos.catalogo.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AreaCorporal {
  PESCOCO("Pescoço"),
  OMBROS("Ombros"),
  BRACOS_PUNHOS("Braços e punhos"),
  PEITO("Peito"),
  COSTAS("Costas"),
  LOMBAR_COLUNA("Lombar e coluna"),
  ABDOMEN_LATERAIS("Abdômen e laterais"),
  FLEXORES_QUADRIL("Flexores do quadril"),
  GLUTEOS("Glúteos"),
  VIRILHA("Virilha e adutores"),
  POSTERIOR_COXA("Posterior da coxa"),
  QUADRICEPS("Quadríceps"),
  PANTURRILHA_TORNOZELO("Panturrilha e tornozelo"),
  PES("Pés");

  private final String nome;
}
