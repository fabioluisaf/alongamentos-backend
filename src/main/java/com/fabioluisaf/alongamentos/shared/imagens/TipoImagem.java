package com.fabioluisaf.alongamentos.shared.imagens;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

final class TipoImagem {

	private TipoImagem() {
	}

	static String detectar(byte[] conteudo) {
		if (comecaCom(conteudo, 0, new byte[] { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' })) {
			return "image/png";
		}

		if (comecaCom(conteudo, 0, new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF })) {
			return "image/jpeg";
		}

		if (comecaCom(conteudo, 0, ascii("RIFF")) && comecaCom(conteudo, 8, ascii("WEBP"))) {
			return "image/webp";
		}

		throw new ImagemInvalidaException("FORMATO_IMAGEM_INVALIDO");
	}

	private static byte[] ascii(String texto) {
		return texto.getBytes(StandardCharsets.US_ASCII);
	}

	private static boolean comecaCom(byte[] conteudo, int posicao, byte[] assinatura) {
		return conteudo.length >= posicao + assinatura.length
				&& Arrays.equals(conteudo, posicao, posicao + assinatura.length, assinatura, 0, assinatura.length);
	}
}
