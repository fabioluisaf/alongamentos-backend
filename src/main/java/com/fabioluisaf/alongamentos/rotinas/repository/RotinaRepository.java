package com.fabioluisaf.alongamentos.rotinas.repository;

import com.fabioluisaf.alongamentos.rotinas.model.Rotina;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RotinaRepository extends JpaRepository<Rotina, UUID> {

  List<Rotina> findAllByOrderByNome();
}
