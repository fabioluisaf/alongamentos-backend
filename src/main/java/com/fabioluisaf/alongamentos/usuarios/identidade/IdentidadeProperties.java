package com.fabioluisaf.alongamentos.usuarios.identidade;

import java.util.List;
import java.util.Locale;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.identidade")
public record IdentidadeProperties(String provedor, List<String> permitidos, Fixo fixo) {

	public IdentidadeProperties {
		provedor = provedor == null || provedor.isBlank() ? "tailscale" : provedor.trim();
		permitidos = permitidos == null ? List.of() : permitidos.stream()
				.filter(valor -> valor != null && !valor.isBlank())
				.map(valor -> valor.trim().toLowerCase(Locale.ROOT))
				.toList();
		fixo = fixo == null ? new Fixo(null, null) : fixo;
	}

	public boolean permite(String sujeito) {
		return permitidos.isEmpty() || permitidos.contains(sujeito);
	}

	public record Fixo(String sujeito, String nome) {
	}
}
