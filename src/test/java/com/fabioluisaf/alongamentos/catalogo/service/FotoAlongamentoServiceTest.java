package com.fabioluisaf.alongamentos.catalogo.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoNaoEncontradoException;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagemAlongamento;
import com.fabioluisaf.alongamentos.catalogo.imagens.ImagensAlongamentos;
import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.FotoAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;
import com.fabioluisaf.alongamentos.catalogo.repository.AlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.FotoAlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.PersonalizacaoRepository;
import com.fabioluisaf.alongamentos.shared.imagens.ImagemEnviada;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

class FotoAlongamentoServiceTest {

  private static final DadosAlongamento POMBO =
      new DadosAlongamento("Pombo", "Quadril", Medida.TEMPO, Lados.UNILATERAL, 30);

  private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};

  private static final long AGORA = 1_765_000_000_000L;

  private AlongamentoRepository alongamentoRepository;
  private PersonalizacaoRepository personalizacaoRepository;
  private FotoAlongamentoRepository fotoRepository;
  private ImagensAlongamentos imagens;
  private FotoAlongamentoService service;

  @BeforeEach
  void configurar() {
    alongamentoRepository = mock(AlongamentoRepository.class);
    personalizacaoRepository = mock(PersonalizacaoRepository.class);
    fotoRepository = mock(FotoAlongamentoRepository.class);
    imagens = mock(ImagensAlongamentos.class);
    service =
        new FotoAlongamentoService(
            alongamentoRepository,
            personalizacaoRepository,
            fotoRepository,
            imagens,
            Clock.fixed(Instant.ofEpochMilli(AGORA), ZoneOffset.UTC));
    when(alongamentoRepository.findById("pombo"))
        .thenReturn(Optional.of(new Alongamento("pombo", AreaCorporal.OMBROS, 1, POMBO)));
  }

  @Test
  void imagemEhAFotoDoUsuarioAntesDaImagemBase() {
    final var comFoto = salva(new Personalizacao("gato"));
    final var base =
        new ImagemAlongamento(new ByteArrayResource(new byte[] {2}), MediaType.IMAGE_JPEG);

    comFoto.usarFoto(AGORA);
    when(personalizacaoRepository.findByAlongamentoCodigo("gato")).thenReturn(Optional.of(comFoto));
    when(fotoRepository.findById(comFoto.getId()))
        .thenReturn(
            Optional.of(new FotoAlongamento(comFoto.getId(), new ImagemEnviada(PNG, "image/png"))));
    when(imagens.buscar("gato")).thenReturn(Optional.of(base));

    final var imagem = service.buscarImagem("gato").orElseThrow();

    assertEquals(MediaType.IMAGE_PNG, imagem.tipo());
    assertArrayEquals(PNG, ((ByteArrayResource) imagem.conteudo()).getByteArray());
  }

  @Test
  void imagemCaiNaBaseSemFotoDoUsuario() {
    final var semFoto = salva(new Personalizacao("pombo"));
    final var base =
        new ImagemAlongamento(new ByteArrayResource(new byte[] {2}), MediaType.IMAGE_JPEG);

    when(personalizacaoRepository.findByAlongamentoCodigo("pombo"))
        .thenReturn(Optional.of(semFoto));
    when(imagens.buscar("pombo")).thenReturn(Optional.of(base));

    assertEquals(Optional.of(base), service.buscarImagem("pombo"));
    assertEquals(Optional.empty(), service.buscarImagem("sapo"));
    verify(fotoRepository, never()).findById(any());
  }

  @Test
  void usarCriaAPersonalizacaoEAFotoQuandoNaoExistem() {
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.empty());
    when(personalizacaoRepository.save(any()))
        .thenAnswer(invocacao -> salva(invocacao.getArgument(0)));
    when(fotoRepository.findById(any())).thenReturn(Optional.empty());

    final var resultado = service.usar("pombo", arquivo());

    final var foto = ArgumentCaptor.forClass(FotoAlongamento.class);
    verify(fotoRepository).save(foto.capture());
    assertArrayEquals(PNG, foto.getValue().getConteudo());
    assertEquals("image/png", foto.getValue().getTipo());
    assertTrue(resultado.personalizado());
    assertEquals(AGORA, resultado.fotoVersao());
    assertEquals(POMBO, resultado.dados());
  }

  @Test
  void usarSubstituiAFotoQueJaExiste() {
    final var personalizacao = salva(new Personalizacao("pombo"));
    final var antiga =
        new FotoAlongamento(
            personalizacao.getId(), new ImagemEnviada(new byte[] {1}, "image/jpeg"));

    when(personalizacaoRepository.findByAlongamentoCodigo("pombo"))
        .thenReturn(Optional.of(personalizacao));
    when(fotoRepository.findById(personalizacao.getId())).thenReturn(Optional.of(antiga));

    service.usar("pombo", arquivo());

    assertArrayEquals(PNG, antiga.getConteudo());
    assertEquals("image/png", antiga.getTipo());
    assertEquals(AGORA, personalizacao.getFotoVersao());
    verify(fotoRepository, never()).save(any());
    verify(personalizacaoRepository, never()).save(any());
  }

  @Test
  void usarRecusaAlongamentoInexistenteAntesDeLerAImagem() {
    assertThrows(AlongamentoNaoEncontradoException.class, () -> service.usar("sapo", arquivo()));
    verifyNoInteractions(fotoRepository);
  }

  @Test
  void removerExcluiAPersonalizacaoQueSoTinhaAFoto() {
    final var personalizacao = salva(new Personalizacao("pombo"));

    personalizacao.usarFoto(AGORA);
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo"))
        .thenReturn(Optional.of(personalizacao));

    final var resultado = service.remover("pombo");

    verify(fotoRepository).deleteById(personalizacao.getId());
    verify(personalizacaoRepository).delete(personalizacao);
    assertFalse(resultado.personalizado());
    assertNull(resultado.fotoVersao());
  }

  @Test
  void removerMantemAsOutrasEdicoes() {
    final var personalizacao = salva(new Personalizacao("pombo"));

    personalizacao.definir(
        POMBO, new DadosAlongamento("Pombo", "Quadril", Medida.TEMPO, Lados.UNILATERAL, 45));
    personalizacao.usarFoto(AGORA);
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo"))
        .thenReturn(Optional.of(personalizacao));

    final var resultado = service.remover("pombo");

    verify(personalizacaoRepository, never()).delete(any());
    assertTrue(resultado.personalizado());
    assertNull(resultado.fotoVersao());
    assertEquals(45, resultado.dados().meta());
  }

  @Test
  void removerSemPersonalizacaoNaoMexeEmNada() {
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.empty());

    final var resultado = service.remover("pombo");

    assertFalse(resultado.personalizado());
    verifyNoInteractions(fotoRepository);
  }

  private static MockMultipartFile arquivo() {
    return new MockMultipartFile("arquivo", "foto.png", "image/png", PNG);
  }

  private static Personalizacao salva(Personalizacao personalizacao) {
    ReflectionTestUtils.setField(personalizacao, "id", UUID.randomUUID());

    return personalizacao;
  }
}
