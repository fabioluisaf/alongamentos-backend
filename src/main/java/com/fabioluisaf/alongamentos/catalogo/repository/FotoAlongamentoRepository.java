package com.fabioluisaf.alongamentos.catalogo.repository;

import com.fabioluisaf.alongamentos.catalogo.model.FotoAlongamento;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FotoAlongamentoRepository extends JpaRepository<FotoAlongamento, UUID> {}
