package com.fabioluisaf.alongamentos.rotinas.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fabioluisaf.alongamentos.catalogo.imagens.ImagensAlongamentos;
import com.fabioluisaf.alongamentos.rotinas.dto.RotinaResponse;
import com.fabioluisaf.alongamentos.rotinas.dto.SalvarRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.model.RotinaDetalhada;
import com.fabioluisaf.alongamentos.rotinas.service.RotinaService;
import com.fabioluisaf.alongamentos.shared.dto.ApiResponse;
import com.fabioluisaf.alongamentos.shared.presentation.ApiResponsePresenter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/rotinas")
@RequiredArgsConstructor
public class RotinaController {

	private final RotinaService service;
	private final ImagensAlongamentos imagens;
	private final ApiResponsePresenter presenter;

	@GetMapping
	public ApiResponse<List<RotinaResponse>> listar() {
		final var comImagem = imagens.disponiveis();

		return presenter.apresentar(service.listar().stream()
				.map(rotina -> RotinaResponse.from(rotina, comImagem))
				.toList());
	}

	@GetMapping("/{id}")
	public ApiResponse<RotinaResponse> buscar(@PathVariable UUID id) {
		return presenter.apresentar(responder(service.buscar(id)));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<RotinaResponse>> criar(@Valid @RequestBody SalvarRotinaBody request) {
		final var rotina = service.criar(request);

		return presenter.apresentarCriado(rotina.id(), responder(rotina));
	}

	@PutMapping("/{id}")
	public ApiResponse<RotinaResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody SalvarRotinaBody request) {
		return presenter.apresentar(responder(service.atualizar(id, request)));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable UUID id) {
		service.excluir(id);

		return ResponseEntity.noContent().build();
	}

	private RotinaResponse responder(RotinaDetalhada rotina) {
		return RotinaResponse.from(rotina, imagens.disponiveis());
	}
}
