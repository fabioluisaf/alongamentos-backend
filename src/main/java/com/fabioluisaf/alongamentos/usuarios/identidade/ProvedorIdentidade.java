package com.fabioluisaf.alongamentos.usuarios.identidade;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

public interface ProvedorIdentidade {

	Optional<IdentidadeExterna> identificar(HttpServletRequest request);
}
