package com.fabioluisaf.alongamentos.catalogo.repository;

import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalizacaoRepository extends JpaRepository<Personalizacao, UUID> {

  Optional<Personalizacao> findByAlongamentoCodigo(String alongamentoCodigo);
}
