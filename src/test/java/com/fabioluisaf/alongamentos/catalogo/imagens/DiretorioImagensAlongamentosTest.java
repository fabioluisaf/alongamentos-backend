package com.fabioluisaf.alongamentos.catalogo.imagens;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;

class DiretorioImagensAlongamentosTest {

  @TempDir private Path diretorio;

  @Test
  void indexaAsImagensPeloNomeDoArquivoEIgnoraOResto() throws IOException {
    Files.writeString(diretorio.resolve("pombo.webp"), "a");
    Files.writeString(diretorio.resolve("sapo.JPG"), "b");
    Files.writeString(diretorio.resolve("mapa.json"), "{}");
    Files.createDirectory(diretorio.resolve("borboleta.png"));

    final var imagens =
        new DiretorioImagensAlongamentos(new ImagensProperties(diretorio.toString()));

    assertEquals(Set.of("pombo", "sapo"), imagens.disponiveis());
    assertEquals(
        MediaType.parseMediaType("image/webp"), imagens.buscar("pombo").orElseThrow().tipo());
    assertEquals(MediaType.IMAGE_JPEG, imagens.buscar("sapo").orElseThrow().tipo());
    assertTrue(imagens.buscar("../pombo").isEmpty());
    assertTrue(imagens.buscar("borboleta").isEmpty());
  }

  @Test
  void semDiretorioConfiguradoNaoTemImagens() {
    final var imagens = new DiretorioImagensAlongamentos(new ImagensProperties(" "));

    assertTrue(imagens.disponiveis().isEmpty());
    assertTrue(imagens.buscar("pombo").isEmpty());
  }

  @Test
  void diretorioInexistenteNaoDerrubaOCatalogo() {
    final var imagens =
        new DiretorioImagensAlongamentos(
            new ImagensProperties(diretorio.resolve("nada").toString()));

    assertTrue(imagens.disponiveis().isEmpty());
  }
}
