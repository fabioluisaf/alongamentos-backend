package com.fabioluisaf.alongamentos.rotinas.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.rotinas.model.CapaRotina;

public interface CapaRotinaRepository extends JpaRepository<CapaRotina, UUID> {
}
