package com.fabioluisaf.alongamentos.rotinas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoInexistenteException;
import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.AreaCorporal;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import com.fabioluisaf.alongamentos.catalogo.service.CatalogoService;
import com.fabioluisaf.alongamentos.rotinas.dto.ItemRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.dto.SalvarRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.exception.RotinaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.model.ItemRotina;
import com.fabioluisaf.alongamentos.rotinas.model.Rotina;
import com.fabioluisaf.alongamentos.rotinas.repository.RotinaRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RotinaServiceTest {

  private RotinaRepository repository;
  private CatalogoService catalogoService;
  private RotinaService service;

  @BeforeEach
  void configurar() {
    repository = mock(RotinaRepository.class);
    catalogoService = mock(CatalogoService.class);
    service = new RotinaService(repository, catalogoService);

    final var catalogo = new LinkedHashMap<String, AlongamentoDoCatalogo>();
    catalogo.put("pombo", alongamento("pombo", "Pombo"));
    catalogo.put("gato", alongamento("gato", "Gato-vaca"));
    when(catalogoService.indexarPorCodigo()).thenReturn(catalogo);
    when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
  }

  @Test
  void criaComONomeSemEspacosEOsItensNaOrdem() {
    final var detalhada =
        service.criar(
            new SalvarRotinaBody(
                "  Manhã  ",
                List.of(
                    new ItemRotinaBody(" gato ", null, null, null),
                    new ItemRotinaBody("pombo", 45, null, null))));

    verify(catalogoService).exigirExistentes(List.of("gato", "pombo"));
    assertEquals("Manhã", detalhada.nome());
    assertEquals(
        List.of("Gato-vaca", "Pombo"),
        detalhada.etapas().stream().map(etapa -> etapa.alongamento().dados().nome()).toList());
  }

  @Test
  void naoSalvaRotinaComAlongamentoInexistente() {
    doThrow(new AlongamentoInexistenteException())
        .when(catalogoService)
        .exigirExistentes(List.of("sapo"));

    assertThrows(
        AlongamentoInexistenteException.class,
        () ->
            service.criar(
                new SalvarRotinaBody(
                    "Manhã", List.of(new ItemRotinaBody("sapo", null, null, null)))));
    verify(repository, never()).save(any());
  }

  @Test
  void atualizaSubstituindoOsItens() {
    final var id = UUID.randomUUID();
    final var rotina = new Rotina();

    rotina.renomear("Antiga");
    rotina.substituirItens(List.of(new ItemRotina("pombo", null)));
    when(repository.findById(id)).thenReturn(Optional.of(rotina));

    final var detalhada =
        service.atualizar(
            id,
            new SalvarRotinaBody("Nova", List.of(new ItemRotinaBody("gato", null, null, null))));

    assertEquals("Nova", detalhada.nome());
    assertEquals(
        List.of("gato"), rotina.getItens().stream().map(ItemRotina::getAlongamentoCodigo).toList());
  }

  @Test
  void recusaRotinaInexistente() {
    final var id = UUID.randomUUID();
    final var request = new SalvarRotinaBody("Nova", List.of());

    assertThrows(RotinaNaoEncontradaException.class, () -> service.buscar(id));
    assertThrows(RotinaNaoEncontradaException.class, () -> service.atualizar(id, request));
    assertThrows(RotinaNaoEncontradaException.class, () -> service.excluir(id));
    verify(repository, never()).delete(any());
  }

  @Test
  void excluiARotinaEncontrada() {
    final var id = UUID.randomUUID();
    final var rotina = new Rotina();

    when(repository.findById(id)).thenReturn(Optional.of(rotina));

    service.excluir(id);

    verify(repository).delete(rotina);
  }

  @Test
  void listaNaOrdemDoRepositorio() {
    final var manha = new Rotina();
    final var noite = new Rotina();

    manha.renomear("Manhã");
    noite.renomear("Noite");
    when(repository.findAllByOrderByNome()).thenReturn(List.of(manha, noite));

    assertEquals(
        List.of("Manhã", "Noite"), service.listar().stream().map(rotina -> rotina.nome()).toList());
  }

  private static AlongamentoDoCatalogo alongamento(String codigo, String nome) {
    return new AlongamentoDoCatalogo(
        codigo,
        AreaCorporal.OMBROS,
        new DadosAlongamento(nome, "Descrição", Medida.TEMPO, Lados.UNILATERAL, 30),
        false,
        null);
  }
}
