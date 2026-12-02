package com.fabioluisaf.alongamentos.catalogo.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;

public interface AlongamentoRepository extends JpaRepository<Alongamento, String> {

	List<Alongamento> findAllByOrderByPosicao();

	long countByCodigoIn(Collection<String> codigos);
}
