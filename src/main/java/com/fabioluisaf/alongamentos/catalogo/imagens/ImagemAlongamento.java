package com.fabioluisaf.alongamentos.catalogo.imagens;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

public record ImagemAlongamento(Resource conteudo, MediaType tipo) {
}
