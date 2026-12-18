package com.fabioluisaf.alongamentos.usuarios.acesso;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioTenantResolver implements CurrentTenantIdentifierResolver<UUID> {

  public static final UUID NENHUM_USUARIO = new UUID(0, 0);

  private final ContextoUsuario contexto;

  @Override
  public UUID resolveCurrentTenantIdentifier() {
    return contexto.atual().orElse(NENHUM_USUARIO);
  }

  @Override
  public boolean validateExistingCurrentSessions() {
    return false;
  }
}
