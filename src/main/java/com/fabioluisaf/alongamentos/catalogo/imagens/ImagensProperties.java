package com.fabioluisaf.alongamentos.catalogo.imagens;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.imagens")
public record ImagensProperties(String diretorio) {

  public ImagensProperties {
    diretorio = diretorio == null || diretorio.isBlank() ? null : diretorio.strip();
  }

  public Path caminho() {
    return diretorio == null ? null : Path.of(diretorio);
  }
}
