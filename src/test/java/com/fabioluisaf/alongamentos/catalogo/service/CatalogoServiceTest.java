package com.fabioluisaf.alongamentos.catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoInexistenteException;
import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoNaoEncontradoException;
import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;
import com.fabioluisaf.alongamentos.catalogo.repository.AlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.PersonalizacaoRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CatalogoServiceTest {

  private static final DadosAlongamento POMBO =
      new DadosAlongamento("Pombo", "Quadril", Medida.TEMPO, Lados.UNILATERAL, 30);

  private static final DadosAlongamento GATO =
      new DadosAlongamento("Gato-vaca", "Coluna", Medida.REPETICOES, Lados.COMPLETO, 10);

  private AlongamentoRepository alongamentoRepository;
  private PersonalizacaoRepository personalizacaoRepository;
  private CatalogoService service;

  @BeforeEach
  void configurar() {
    alongamentoRepository = mock(AlongamentoRepository.class);
    personalizacaoRepository = mock(PersonalizacaoRepository.class);
    service = new CatalogoService(alongamentoRepository, personalizacaoRepository);
  }

  @Test
  void listaNaOrdemDoCatalogoComAsPersonalizacoesDoUsuario() {
    final var personalizacao = new Personalizacao("gato");

    personalizacao.definir(
        GATO, new DadosAlongamento("Gato-vaca", "Coluna", Medida.REPETICOES, Lados.COMPLETO, 15));
    when(alongamentoRepository.findAllByOrderByPosicao()).thenReturn(List.of(pombo(), gato()));
    when(personalizacaoRepository.findAll()).thenReturn(List.of(personalizacao));

    final var catalogo = service.listar();

    assertEquals(List.of("pombo", "gato"), catalogo.stream().map(item -> item.codigo()).toList());
    assertFalse(catalogo.get(0).personalizado());
    assertEquals(POMBO, catalogo.get(0).dados());
    assertTrue(catalogo.get(1).personalizado());
    assertEquals(15, catalogo.get(1).dados().meta());
  }

  @Test
  void indexaPorCodigoMantendoAOrdem() {
    when(alongamentoRepository.findAllByOrderByPosicao()).thenReturn(List.of(pombo(), gato()));

    assertEquals(List.of("pombo", "gato"), List.copyOf(service.indexarPorCodigo().keySet()));
  }

  @Test
  void exigeQueTodosOsCodigosExistamContandoRepetidosUmaVez() {
    when(alongamentoRepository.countByCodigoIn(Set.of("pombo", "gato"))).thenReturn(2L, 1L);

    service.exigirExistentes(List.of("pombo", "gato", "pombo"));

    assertThrows(
        AlongamentoInexistenteException.class,
        () -> service.exigirExistentes(List.of("pombo", "gato")));
  }

  @Test
  void buscaComAPersonalizacaoOuRecusaCodigoInexistente() {
    when(alongamentoRepository.findById("pombo")).thenReturn(Optional.of(pombo()));
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.empty());

    assertEquals(POMBO, service.buscar("pombo").dados());
    assertThrows(AlongamentoNaoEncontradoException.class, () -> service.buscar("sapo"));
  }

  @Test
  void personalizarSalvaSoOQueMudou() {
    when(alongamentoRepository.findById("pombo")).thenReturn(Optional.of(pombo()));
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.empty());
    when(personalizacaoRepository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));

    final var resultado =
        service.personalizar(
            "pombo", new DadosAlongamento("Pombo", "Quadril", Medida.TEMPO, Lados.UNILATERAL, 45));

    assertTrue(resultado.personalizado());
    assertEquals(45, resultado.dados().meta());
    verify(personalizacaoRepository).save(any());
  }

  @Test
  void personalizarIgualAoCatalogoSemPersonalizacaoSalvaNaoGravaNada() {
    when(alongamentoRepository.findById("pombo")).thenReturn(Optional.of(pombo()));
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.empty());

    final var resultado = service.personalizar("pombo", POMBO);

    assertFalse(resultado.personalizado());
    verify(personalizacaoRepository, never()).save(any());
    verify(personalizacaoRepository, never()).delete(any());
  }

  @Test
  void personalizarIgualAoCatalogoExcluiAPersonalizacaoSalva() {
    final var salva = salva(new Personalizacao("pombo"));

    salva.definir(
        POMBO, new DadosAlongamento("Pombo", "Quadril", Medida.TEMPO, Lados.UNILATERAL, 45));
    when(alongamentoRepository.findById("pombo")).thenReturn(Optional.of(pombo()));
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.of(salva));

    final var resultado = service.personalizar("pombo", POMBO);

    assertFalse(resultado.personalizado());
    verify(personalizacaoRepository).delete(salva);
    verify(personalizacaoRepository, never()).save(any());
  }

  @Test
  void restaurarExcluiAPersonalizacaoEDevolveOCatalogoBase() {
    final var salva = salva(new Personalizacao("pombo"));

    when(alongamentoRepository.findById("pombo")).thenReturn(Optional.of(pombo()));
    when(personalizacaoRepository.findByAlongamentoCodigo("pombo")).thenReturn(Optional.of(salva));

    final var resultado = service.restaurar("pombo");

    assertFalse(resultado.personalizado());
    assertEquals(POMBO, resultado.dados());
    verify(personalizacaoRepository).delete(salva);
    assertThrows(AlongamentoNaoEncontradoException.class, () -> service.restaurar("sapo"));
  }

  private static Alongamento pombo() {
    return new Alongamento("pombo", AreaCorporal.OMBROS, 1, POMBO);
  }

  private static Alongamento gato() {
    return new Alongamento("gato", AreaCorporal.PESCOCO, 2, GATO);
  }

  private static Personalizacao salva(Personalizacao personalizacao) {
    ReflectionTestUtils.setField(personalizacao, "id", UUID.randomUUID());

    return personalizacao;
  }
}
