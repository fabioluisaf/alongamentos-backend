package com.fabioluisaf.alongamentos.rotinas.dto;

import com.fabioluisaf.alongamentos.rotinas.model.ItemRotina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SalvarRotinaBody(
    @NotBlank @Size(max = 100) String nome,
    @NotNull @Size(max = 200) List<@NotNull @Valid ItemRotinaBody> itens) {
  public List<ItemRotina> itensDaRotina() {
    return itens.stream().map(ItemRotinaBody::toEntity).toList();
  }
}
