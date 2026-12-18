package com.fabioluisaf.alongamentos.usuarios.model;

import com.fabioluisaf.starter.persistencia.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;
import lombok.Getter;
import org.hibernate.annotations.TenantId;

@Getter
@MappedSuperclass
@SuppressWarnings("java:S2160")
public abstract class EntidadeDoUsuario extends EntidadeBase {

  @TenantId
  @Column(name = "usuario_id", nullable = false, updatable = false)
  private UUID usuarioId;
}
