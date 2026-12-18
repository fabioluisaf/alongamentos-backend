package com.fabioluisaf.alongamentos.rotinas.dto;

import com.fabioluisaf.alongamentos.catalogo.dto.AlongamentoResponse;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.rotinas.model.EtapaRotina;
import java.util.Set;

public record EtapaRotinaResponse(
    AlongamentoResponse alongamento,
    Medida medida,
    Lados lados,
    int meta,
    boolean metaPersonalizada) {

  public static EtapaRotinaResponse from(EtapaRotina etapa, Set<String> comImagem) {
    return new EtapaRotinaResponse(
        AlongamentoResponse.from(etapa.alongamento(), comImagem),
        etapa.medida(),
        etapa.lados(),
        etapa.meta(),
        etapa.metaPersonalizada());
  }
}
