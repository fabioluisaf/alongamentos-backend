package com.fabioluisaf.alongamentos.rotinas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record IconeRotinaBody(

	@NotBlank
	@Pattern(regexp = "[a-z0-9-]{1,40}")
	String icone
) {
}
