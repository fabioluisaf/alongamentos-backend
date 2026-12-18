package com.fabioluisaf.alongamentos.catalogo.dto;

import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;

public record AreaResponse(AreaCorporal codigo, String nome) {

  public static AreaResponse from(AreaCorporal area) {
    return new AreaResponse(area, area.getNome());
  }
}
