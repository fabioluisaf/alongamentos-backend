package com.fabioluisaf.alongamentos.catalogo.controller;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fabioluisaf.alongamentos.catalogo.dto.AlongamentoResponse;
import com.fabioluisaf.alongamentos.catalogo.dto.AreaResponse;
import com.fabioluisaf.alongamentos.catalogo.dto.SalvarAlongamentoBody;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagemAlongamento;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagensAlongamentos;
import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.service.CatalogoService;
import com.fabioluisaf.alongamentos.catalogo.service.FotoAlongamentoService;
import com.fabioluisaf.alongamentos.shared.dto.ApiResponse;
import com.fabioluisaf.alongamentos.shared.presentation.ApiResponsePresenter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

	private static final CacheControl CACHE_DAS_IMAGENS = CacheControl.maxAge(Duration.ofDays(7)).cachePrivate();

	private final CatalogoService service;
	private final FotoAlongamentoService fotoService;
	private final ImagensAlongamentos imagens;
	private final ApiResponsePresenter presenter;

	@GetMapping
	public ApiResponse<List<AlongamentoResponse>> listar() {
		final var comImagem = imagens.disponiveis();

		return presenter.apresentar(service.listar().stream()
				.map(alongamento -> AlongamentoResponse.from(alongamento, comImagem))
				.toList());
	}

	@GetMapping("/areas")
	public ApiResponse<List<AreaResponse>> listarAreas() {
		return presenter.apresentar(Arrays.stream(AreaCorporal.values()).map(AreaResponse::from).toList());
	}

	@GetMapping("/{codigo}")
	public ApiResponse<AlongamentoResponse> buscar(@PathVariable String codigo) {
		return apresentar(service.buscar(codigo));
	}

	@PutMapping("/{codigo}")
	public ApiResponse<AlongamentoResponse> personalizar(
			@PathVariable String codigo, @Valid @RequestBody SalvarAlongamentoBody request) {

		return apresentar(service.personalizar(codigo, request.toDados()));
	}

	@DeleteMapping("/{codigo}/personalizacao")
	public ApiResponse<AlongamentoResponse> restaurar(@PathVariable String codigo) {
		return apresentar(service.restaurar(codigo));
	}

	@GetMapping("/{codigo}/imagem")
	public ResponseEntity<Resource> buscarImagem(@PathVariable String codigo) {
		return fotoService.buscar(codigo)
				.map(foto -> new ImagemAlongamento(
						new ByteArrayResource(foto.getConteudo()), MediaType.parseMediaType(foto.getTipo())))
				.or(() -> imagens.buscar(codigo))
				.map(imagem -> ResponseEntity.ok()
						.contentType(imagem.tipo())
						.cacheControl(CACHE_DAS_IMAGENS)
						.body(imagem.conteudo()))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PutMapping(path = "/{codigo}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ApiResponse<AlongamentoResponse> usarFoto(
			@PathVariable String codigo, @RequestParam("arquivo") MultipartFile arquivo) {

		return apresentar(fotoService.usar(codigo, arquivo));
	}

	@DeleteMapping("/{codigo}/foto")
	public ApiResponse<AlongamentoResponse> removerFoto(@PathVariable String codigo) {
		return apresentar(fotoService.remover(codigo));
	}

	private ApiResponse<AlongamentoResponse> apresentar(AlongamentoDoCatalogo alongamento) {
		return presenter.apresentar(AlongamentoResponse.from(alongamento, imagens.disponiveis()));
	}
}
