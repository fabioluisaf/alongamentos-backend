package com.fabioluisaf.alongamentos.shared.imagens;

import com.fabioluisaf.starter.erro.NegocioException;
import org.springframework.http.HttpStatus;

public class ImagemInvalidaException extends NegocioException {

  public ImagemInvalidaException(String codigo) {
    super(HttpStatus.BAD_REQUEST, codigo);
  }
}
