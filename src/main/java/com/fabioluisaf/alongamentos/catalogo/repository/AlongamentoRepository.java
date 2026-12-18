package com.fabioluisaf.alongamentos.catalogo.repository;

import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlongamentoRepository extends JpaRepository<Alongamento, String> {

  List<Alongamento> findAllByOrderByPosicao();

  long countByCodigoIn(Collection<String> codigos);
}
