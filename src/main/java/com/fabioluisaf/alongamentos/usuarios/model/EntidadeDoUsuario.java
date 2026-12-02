package com.fabioluisaf.alongamentos.usuarios.model;

import java.util.UUID;

import org.hibernate.annotations.TenantId;

import com.fabioluisaf.alongamentos.shared.model.EntidadeBase;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@Getter
@MappedSuperclass
@SuppressWarnings("java:S2160")
public abstract class EntidadeDoUsuario extends EntidadeBase {

	@TenantId
	@Column(name = "usuario_id", nullable = false, updatable = false)
	private UUID usuarioId;
}
