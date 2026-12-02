package com.fabioluisaf.alongamentos.catalogo.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;

public interface PersonalizacaoRepository extends JpaRepository<Personalizacao, UUID> {

	Optional<Personalizacao> findByAlongamentoCodigo(String alongamentoCodigo);
}
