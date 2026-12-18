package com.fabioluisaf.alongamentos.usuarios.controller;

import com.fabioluisaf.alongamentos.usuarios.acesso.ContextoUsuario;
import com.fabioluisaf.alongamentos.usuarios.dto.UsuarioAtualResponse;
import com.fabioluisaf.alongamentos.usuarios.repository.UsuarioRepository;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class UsuarioController {

  private final ContextoUsuario contexto;
  private final UsuarioRepository repository;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<UsuarioAtualResponse> buscar() {
    final var usuario = repository.findById(contexto.exigir()).orElseThrow();

    return presenter.apresentar(UsuarioAtualResponse.from(usuario));
  }
}
