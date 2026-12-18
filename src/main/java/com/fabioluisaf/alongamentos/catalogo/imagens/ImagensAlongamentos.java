package com.fabioluisaf.alongamentos.catalogo.imagens;

import java.util.Optional;
import java.util.Set;

public interface ImagensAlongamentos {

  Set<String> disponiveis();

  Optional<ImagemAlongamento> buscar(String codigo);
}
