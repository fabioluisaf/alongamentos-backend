package com.fabioluisaf.alongamentos.usuarios.dto;

import com.fabioluisaf.alongamentos.usuarios.model.Usuario;
import java.util.UUID;

public record UsuarioAtualResponse(UUID id, String nome) {

  public static UsuarioAtualResponse from(Usuario usuario) {
    return new UsuarioAtualResponse(usuario.getId(), usuario.getNome());
  }
}
