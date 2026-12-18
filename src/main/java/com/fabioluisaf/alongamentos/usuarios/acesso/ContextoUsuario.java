package com.fabioluisaf.alongamentos.usuarios.acesso;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Component
public class ContextoUsuario {

  public static final String ATRIBUTO = ContextoUsuario.class.getName() + ".USUARIO_ATUAL";

  public Optional<UUID> atual() {
    final var atributos = RequestContextHolder.getRequestAttributes();

    if (atributos == null) {
      return Optional.empty();
    }

    return Optional.ofNullable(
        (UUID) atributos.getAttribute(ATRIBUTO, RequestAttributes.SCOPE_REQUEST));
  }

  public UUID exigir() {
    return atual()
        .orElseThrow(() -> new IllegalStateException("Requisição sem usuário identificado"));
  }
}
