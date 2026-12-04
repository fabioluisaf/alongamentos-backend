package com.fabioluisaf.alongamentos.shared.imagens;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.web.multipart.MultipartFile;

public record ImagemEnviada(byte[] conteudo, String tipo) {

	public static final int TAMANHO_MAXIMO = 1024 * 1024;

	public static ImagemEnviada de(MultipartFile arquivo) {
		if (arquivo == null || arquivo.isEmpty()) {
			throw new ImagemInvalidaException("IMAGEM_OBRIGATORIA");
		}

		if (arquivo.getSize() > TAMANHO_MAXIMO) {
			throw new ImagemInvalidaException("IMAGEM_MUITO_GRANDE");
		}

		final var conteudo = ler(arquivo);

		return new ImagemEnviada(conteudo, TipoImagem.detectar(conteudo));
	}

	private static byte[] ler(MultipartFile arquivo) {
		try {
			return arquivo.getBytes();
		} catch (IOException excecao) {
			throw new UncheckedIOException(excecao);
		}
	}
}
