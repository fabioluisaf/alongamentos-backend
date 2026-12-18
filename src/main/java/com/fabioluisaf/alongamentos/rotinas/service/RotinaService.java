package com.fabioluisaf.alongamentos.rotinas.service;

import com.fabioluisaf.alongamentos.catalogo.service.CatalogoService;
import com.fabioluisaf.alongamentos.rotinas.dto.SalvarRotinaBody;
import com.fabioluisaf.alongamentos.rotinas.exception.RotinaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.model.ItemRotina;
import com.fabioluisaf.alongamentos.rotinas.model.Rotina;
import com.fabioluisaf.alongamentos.rotinas.model.RotinaDetalhada;
import com.fabioluisaf.alongamentos.rotinas.repository.RotinaRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RotinaService {

  private final RotinaRepository repository;
  private final CatalogoService catalogoService;

  public List<RotinaDetalhada> listar() {
    final var catalogo = catalogoService.indexarPorCodigo();

    return repository.findAllByOrderByNome().stream()
        .map(rotina -> RotinaDetalhada.de(rotina, catalogo))
        .toList();
  }

  public RotinaDetalhada buscar(UUID id) {
    return detalhar(exigir(id));
  }

  @Transactional
  public RotinaDetalhada criar(SalvarRotinaBody request) {
    final var rotina = new Rotina();

    preencher(rotina, request);

    return detalhar(repository.save(rotina));
  }

  @Transactional
  public RotinaDetalhada atualizar(UUID id, SalvarRotinaBody request) {
    final var rotina = exigir(id);

    preencher(rotina, request);

    return detalhar(repository.save(rotina));
  }

  @Transactional
  public void excluir(UUID id) {
    repository.delete(exigir(id));
  }

  private Rotina exigir(UUID id) {
    return repository.findById(id).orElseThrow(RotinaNaoEncontradaException::new);
  }

  private RotinaDetalhada detalhar(Rotina rotina) {
    return RotinaDetalhada.de(rotina, catalogoService.indexarPorCodigo());
  }

  private void preencher(Rotina rotina, SalvarRotinaBody request) {
    final var itens = request.itensDaRotina();

    catalogoService.exigirExistentes(itens.stream().map(ItemRotina::getAlongamentoCodigo).toList());
    rotina.renomear(request.nome().strip());
    rotina.substituirItens(itens);
  }
}
