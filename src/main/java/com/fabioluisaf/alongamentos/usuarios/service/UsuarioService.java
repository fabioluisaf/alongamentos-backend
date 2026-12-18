package com.fabioluisaf.alongamentos.usuarios.service;

import com.fabioluisaf.alongamentos.usuarios.model.Usuario;
import com.fabioluisaf.alongamentos.usuarios.repository.UsuarioRepository;
import com.fabioluisaf.starter.identidade.IdentidadeExterna;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class UsuarioService {

  private final UsuarioRepository repository;
  private final TransactionTemplate transacao;
  private final Clock relogio;

  public Usuario identificar(IdentidadeExterna identidade) {
    try {
      return Objects.requireNonNull(transacao.execute(_ -> buscarOuCriar(identidade)));
    } catch (DataIntegrityViolationException _) {
      return repository
          .findByProvedorAndSujeito(identidade.provedor(), identidade.sujeito())
          .orElseThrow();
    }
  }

  private Usuario buscarOuCriar(IdentidadeExterna identidade) {
    return repository
        .findByProvedorAndSujeito(identidade.provedor(), identidade.sujeito())
        .map(usuario -> atualizarNome(usuario, identidade.nome()))
        .orElseGet(() ->
            repository.saveAndFlush(
                new Usuario(
                    identidade.provedor(),
                    identidade.sujeito(),
                    identidade.nome(),
                    Instant.now(relogio))));
  }

  private Usuario atualizarNome(Usuario usuario, String nome) {
    if (!usuario.getNome().equals(nome)) {
      usuario.setNome(nome);
    }

    return usuario;
  }
}
