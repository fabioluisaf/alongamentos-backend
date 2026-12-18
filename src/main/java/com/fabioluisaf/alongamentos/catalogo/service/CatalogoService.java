package com.fabioluisaf.alongamentos.catalogo.service;

import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoInexistenteException;
import com.fabioluisaf.alongamentos.catalogo.exception.AlongamentoNaoEncontradoException;
import com.fabioluisaf.alongamentos.catalogo.model.Alongamento;
import com.fabioluisaf.alongamentos.catalogo.model.AlongamentoDoCatalogo;
import com.fabioluisaf.alongamentos.catalogo.model.DadosAlongamento;
import com.fabioluisaf.alongamentos.catalogo.model.Personalizacao;
import com.fabioluisaf.alongamentos.catalogo.repository.AlongamentoRepository;
import com.fabioluisaf.alongamentos.catalogo.repository.PersonalizacaoRepository;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogoService {

  private final AlongamentoRepository alongamentoRepository;
  private final PersonalizacaoRepository personalizacaoRepository;

  public List<AlongamentoDoCatalogo> listar() {
    final var personalizacoes =
        personalizacaoRepository.findAll().stream()
            .collect(Collectors.toMap(Personalizacao::getAlongamentoCodigo, Function.identity()));

    return alongamentoRepository.findAllByOrderByPosicao().stream()
        .map(base ->
            AlongamentoDoCatalogo.de(
                base, Optional.ofNullable(personalizacoes.get(base.getCodigo()))))
        .toList();
  }

  public Map<String, AlongamentoDoCatalogo> indexarPorCodigo() {
    return listar().stream()
        .collect(
            Collectors.toMap(
                AlongamentoDoCatalogo::codigo,
                Function.identity(),
                (primeiro, _) -> primeiro,
                LinkedHashMap::new));
  }

  public AlongamentoDoCatalogo buscar(String codigo) {
    return AlongamentoDoCatalogo.de(
        exigir(codigo), personalizacaoRepository.findByAlongamentoCodigo(codigo));
  }

  public void exigirExistentes(Collection<String> codigos) {
    final var distintos = new HashSet<>(codigos);

    if (alongamentoRepository.countByCodigoIn(distintos) != distintos.size()) {
      throw new AlongamentoInexistenteException();
    }
  }

  @Transactional
  public AlongamentoDoCatalogo personalizar(String codigo, DadosAlongamento desejado) {
    final var base = exigir(codigo);
    final var personalizacao =
        personalizacaoRepository
            .findByAlongamentoCodigo(codigo)
            .orElseGet(() -> new Personalizacao(codigo));

    personalizacao.definir(base.dados(), desejado);

    if (personalizacao.vazia()) {
      excluirSeSalva(personalizacao);

      return AlongamentoDoCatalogo.de(base, Optional.empty());
    }

    return AlongamentoDoCatalogo.de(
        base, Optional.of(personalizacaoRepository.save(personalizacao)));
  }

  @Transactional
  public AlongamentoDoCatalogo restaurar(String codigo) {
    final var base = exigir(codigo);

    personalizacaoRepository
        .findByAlongamentoCodigo(codigo)
        .ifPresent(personalizacaoRepository::delete);

    return AlongamentoDoCatalogo.de(base, Optional.empty());
  }

  private Alongamento exigir(String codigo) {
    return alongamentoRepository
        .findById(codigo)
        .orElseThrow(AlongamentoNaoEncontradoException::new);
  }

  private void excluirSeSalva(Personalizacao personalizacao) {
    if (personalizacao.getId() != null) {
      personalizacaoRepository.delete(personalizacao);
    }
  }
}
