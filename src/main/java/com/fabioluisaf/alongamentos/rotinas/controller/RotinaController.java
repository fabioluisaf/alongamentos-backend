package com.fabioluisaf.alongamentos.rotinas.controller;

import com.fabioluisaf.alongamentos.catalogo.imagens.ImagensAlongamentos;
import com.fabioluisaf.alongamentos.rotinas.dto.IconeRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.dto.RotinaResponse;
import com.fabioluisaf.alongamentos.rotinas.dto.SalvarRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.model.RotinaDetalhada;
import com.fabioluisaf.alongamentos.rotinas.service.CapaRotinaService;
import com.fabioluisaf.alongamentos.rotinas.service.RotinaService;
import com.fabioluisaf.starter.resposta.ApiResponse;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rotinas")
@RequiredArgsConstructor
public class RotinaController {

  private static final CacheControl CACHE_DA_CAPA =
      CacheControl.maxAge(Duration.ofDays(30)).cachePrivate();

  private final RotinaService service;
  private final CapaRotinaService capaService;
  private final ImagensAlongamentos imagens;
  private final ApiResponsePresenter presenter;

  @GetMapping
  public ApiResponse<List<RotinaResponse>> listar() {
    final var comImagem = imagens.disponiveis();

    return presenter.apresentar(
        service.listar().stream().map(rotina -> RotinaResponse.from(rotina, comImagem)).toList());
  }

  @GetMapping("/{id}")
  public ApiResponse<RotinaResponse> buscar(@PathVariable UUID id) {
    return presenter.apresentar(responder(service.buscar(id)));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<RotinaResponse>> criar(
      @Valid @RequestBody SalvarRotinaBody request) {
    final var rotina = service.criar(request);

    return presenter.apresentarCriado(rotina.id(), responder(rotina));
  }

  @PutMapping("/{id}")
  public ApiResponse<RotinaResponse> atualizar(
      @PathVariable UUID id, @Valid @RequestBody SalvarRotinaBody request) {
    return presenter.apresentar(responder(service.atualizar(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    service.excluir(id);

    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/capa")
  public ResponseEntity<byte[]> buscarCapa(@PathVariable UUID id) {
    final var capa = capaService.buscarFoto(id);

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(capa.getTipo()))
        .cacheControl(CACHE_DA_CAPA)
        .body(capa.getConteudo());
  }

  @PutMapping(path = "/{id}/capa", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ApiResponse<RotinaResponse> usarFoto(
      @PathVariable UUID id, @RequestParam("arquivo") MultipartFile arquivo) {
    capaService.usarFoto(id, arquivo);

    return presenter.apresentar(responder(service.buscar(id)));
  }

  @PutMapping("/{id}/icone")
  public ApiResponse<RotinaResponse> usarIcone(
      @PathVariable UUID id, @Valid @RequestBody IconeRotinaBody request) {
    capaService.usarIcone(id, request.icone());

    return presenter.apresentar(responder(service.buscar(id)));
  }

  @DeleteMapping("/{id}/capa")
  public ApiResponse<RotinaResponse> removerCapa(@PathVariable UUID id) {
    capaService.removerCapa(id);

    return presenter.apresentar(responder(service.buscar(id)));
  }

  private RotinaResponse responder(RotinaDetalhada rotina) {
    return RotinaResponse.from(rotina, imagens.disponiveis());
  }
}
