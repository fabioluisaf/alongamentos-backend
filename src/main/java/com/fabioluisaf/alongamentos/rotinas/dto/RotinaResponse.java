package com.fabioluisaf.alongamentos.rotinas.dto;

import com.fabioluisaf.alongamentos.rotinas.model.RotinaDetalhada;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record RotinaResponse(
    UUID id,
    String nome,
    String icone,
    Long capaVersao,
    int segundos,
    List<EtapaRotinaResponse> etapas) {

  public static RotinaResponse from(RotinaDetalhada rotina, Set<String> comImagem) {
    return new RotinaResponse(
        rotina.id(),
        rotina.nome(),
        rotina.icone(),
        rotina.capaVersao(),
        rotina.segundos(),
        rotina.etapas().stream().map(etapa -> EtapaRotinaResponse.from(etapa, comImagem)).toList());
  }
}
