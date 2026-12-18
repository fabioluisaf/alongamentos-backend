package com.fabioluisaf.alongamentos.shared.imagens;

import com.fabioluisaf.starter.imagem.TipoImagem;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Set;
import org.springframework.web.multipart.MultipartFile;

public record ImagemEnviada(byte[] conteudo, String tipo) {

  public static final int TAMANHO_MAXIMO = 1024 * 1024;

  private static final Set<TipoImagem> TIPOS_ACEITOS =
      Set.of(TipoImagem.PNG, TipoImagem.JPEG, TipoImagem.WEBP);

  public static ImagemEnviada de(MultipartFile arquivo) {
    if (arquivo == null || arquivo.isEmpty()) {
      throw new ImagemInvalidaException("IMAGEM_OBRIGATORIA");
    }

    if (arquivo.getSize() > TAMANHO_MAXIMO) {
      throw new ImagemInvalidaException("IMAGEM_MUITO_GRANDE");
    }

    final var conteudo = ler(arquivo);

    final var tipo =
        TipoImagem.detectar(conteudo)
            .filter(TIPOS_ACEITOS::contains)
            .orElseThrow(() -> new ImagemInvalidaException("FORMATO_IMAGEM_INVALIDO"));

    return new ImagemEnviada(conteudo, tipo.getMimeType());
  }

  private static byte[] ler(MultipartFile arquivo) {
    try {
      return arquivo.getBytes();
    } catch (IOException excecao) {
      throw new UncheckedIOException(excecao);
    }
  }
}
