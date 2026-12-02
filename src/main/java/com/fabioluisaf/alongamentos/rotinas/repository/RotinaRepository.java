package com.fabioluisaf.alongamentos.rotinas.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.rotinas.model.Rotina;

public interface RotinaRepository extends JpaRepository<Rotina, UUID> {

	List<Rotina> findAllByOrderByNome();
}
