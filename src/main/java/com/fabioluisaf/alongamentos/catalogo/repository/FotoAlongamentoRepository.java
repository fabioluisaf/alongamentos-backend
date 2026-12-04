package com.fabioluisaf.alongamentos.catalogo.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.catalogo.model.FotoAlongamento;

public interface FotoAlongamentoRepository extends JpaRepository<FotoAlongamento, UUID> {
}
