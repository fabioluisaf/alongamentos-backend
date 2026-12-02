package com.fabioluisaf.alongamentos.usuarios.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fabioluisaf.alongamentos.usuarios.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

	Optional<Usuario> findByProvedorAndSujeito(String provedor, String sujeito);
}
