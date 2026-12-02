package com.fabioluisaf.alongamentos.rotinas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ItemRotina {

	@Column(name = "alongamento_codigo", nullable = false, length = 60)
	private String alongamentoCodigo;

	private Integer meta;
}
