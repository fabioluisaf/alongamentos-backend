package com.fabioluisaf.alongamentos.catalogo.service;

import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoNaoEncontradoException;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagemAlongamento;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagensAlongamentos;
import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;
import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.FotoAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;
import com.fabioluisaf.alongamentos.catalogo.repository.AlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.FotoAlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.PersonalizacaoRepository;
import com.fabioluisaf.alongamentos.shared.imagens.ImagemEnviada;
import java.time.Clock;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FotoAlongamentoService {

  private final AlongamentoRepository alongamentoRepository;
  private final PersonalizacaoRepository personalizacaoRepository;
  private final FotoAlongamentoRepository fotoRepository;
  private final ImagensAlongamentos imagens;
  private final Clock relogio;

  public Optional<ImagemAlongamento> buscarImagem(String codigo) {
    return buscarFoto(codigo)
        .map(foto ->
            new ImagemAlongamento(
                new ByteArrayResource(foto.getConteudo()),
                MediaType.parseMediaType(foto.getTipo())))
        .or(() -> imagens.buscar(codigo));
  }

  @Transactional
  public AlongamentoDoCatalogo usar(String codigo, MultipartFile arquivo) {
    final var base = exigir(codigo);
    final var imagem = ImagemEnviada.de(arquivo);
    final var personalizacao =
        personalizacaoRepository
            .findByAlongamentoCodigo(codigo)
            .orElseGet(() -> personalizacaoRepository.save(new Personalizacao(codigo)));

    fotoRepository
        .findById(personalizacao.getId())
        .ifPresentOrElse(
            foto -> foto.substituir(imagem),
            () -> fotoRepository.save(new FotoAlongamento(personalizacao.getId(), imagem)));
    personalizacao.usarFoto(relogio.millis());

    return AlongamentoDoCatalogo.de(base, Optional.of(personalizacao));
  }

  @Transactional
  public AlongamentoDoCatalogo remover(String codigo) {
    final var base = exigir(codigo);
    final var personalizacao = personalizacaoRepository.findByAlongamentoCodigo(codigo);

    personalizacao.ifPresent(this::removerFoto);

    return AlongamentoDoCatalogo.de(base, personalizacao.filter(valor -> !valor.vazia()));
  }

  private void removerFoto(Personalizacao personalizacao) {
    fotoRepository.deleteById(personalizacao.getId());
    personalizacao.removerFoto();

    if (personalizacao.vazia()) {
      personalizacaoRepository.delete(personalizacao);
    }
  }

  private Optional<FotoAlongamento> buscarFoto(String codigo) {
    return personalizacaoRepository
        .findByAlongamentoCodigo(codigo)
        .filter(personalizacao -> personalizacao.getFotoVersao() != null)
        .flatMap(personalizacao -> fotoRepository.findById(personalizacao.getId()));
  }

  private Alongamento exigir(String codigo) {
    return alongamentoRepository
        .findById(codigo)
        .orElseThrow(AlongamentoNaoEncontradoException::new);
  }
}
