package com.fabioluisaf.alongamentos.rotinas.dto;

import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.rotinas.model.ItemRotina;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ItemRotinaBody(

	@NotBlank
	@Size(max = 60)
	String alongamento,

	@Positive
	@Max(3600)
	Integer meta,

	Medida medida
) {
	@AssertTrue(message = "a medida precisa vir com a meta")
	public boolean isMedidaComMeta() {
		return medida == null || meta != null;
	}

	public ItemRotina toEntity() {
		return new ItemRotina(alongamento.strip(), meta, medida);
	}
}
