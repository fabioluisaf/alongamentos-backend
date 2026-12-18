package com.fabioluisaf.alongamentos.catalogo.dto;

import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SalvarAlongamentoBody(
    @NotBlank @Size(max = 100) String nome,
    @NotBlank @Size(max = 1000) String descricao,
    @NotNull Medida medida,
    @NotNull Lados lados,
    @NotNull @Positive @Max(3600) Integer meta) {
  public DadosAlongamento toDados() {
    return new DadosAlongamento(nome.strip(), descricao.strip(), medida, lados, meta);
  }
}
