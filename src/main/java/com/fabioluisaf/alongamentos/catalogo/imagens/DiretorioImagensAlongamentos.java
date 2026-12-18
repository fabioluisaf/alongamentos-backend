package com.fabioluisaf.alongamentos.catalogo.imagens;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class DiretorioImagensAlongamentos implements ImagensAlongamentos {

  private static final Map<String, MediaType> TIPOS =
      Map.of(
          "webp", MediaType.parseMediaType("image/webp"),
          "jpg", MediaType.IMAGE_JPEG,
          "jpeg", MediaType.IMAGE_JPEG,
          "png", MediaType.IMAGE_PNG);

  private final Path diretorio;

  public DiretorioImagensAlongamentos(ImagensProperties properties) {
    this.diretorio = properties.caminho();
  }

  @Override
  public Set<String> disponiveis() {
    return indice().keySet();
  }

  @Override
  public Optional<ImagemAlongamento> buscar(String codigo) {
    return Optional.ofNullable(indice().get(codigo))
        .map(arquivo ->
            new ImagemAlongamento(new FileSystemResource(arquivo), TIPOS.get(extensao(arquivo))));
  }

  private Map<String, Path> indice() {
    if (diretorio == null || !Files.isDirectory(diretorio)) {
      return Map.of();
    }

    try (final var arquivos = Files.list(diretorio)) {
      return arquivos
          .filter(Files::isRegularFile)
          .filter(arquivo -> TIPOS.containsKey(extensao(arquivo)))
          .collect(
              Collectors.toMap(
                  DiretorioImagensAlongamentos::codigo,
                  arquivo -> arquivo,
                  (primeiro, _) -> primeiro));
    } catch (IOException excecao) {
      throw new UncheckedIOException(excecao);
    }
  }

  private static String codigo(Path arquivo) {
    final var nome = arquivo.getFileName().toString();

    return nome.substring(0, nome.lastIndexOf('.'));
  }

  private static String extensao(Path arquivo) {
    final var nome = arquivo.getFileName().toString();
    final var ponto = nome.lastIndexOf('.');

    return ponto < 0 ? "" : nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
  }
}
