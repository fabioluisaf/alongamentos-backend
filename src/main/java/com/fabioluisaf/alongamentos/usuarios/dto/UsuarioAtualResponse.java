package com.fabioluisaf.alongamentos.usuarios.dto;

import java.util.UUID;

import com.fabioluisaf.alongamentos.usuarios.model.Usuario;

public record UsuarioAtualResponse(UUID id, String nome) {

	public static UsuarioAtualResponse from(Usuario usuario) {
		return new UsuarioAtualResponse(usuario.getId(), usuario.getNome());
	}
}
