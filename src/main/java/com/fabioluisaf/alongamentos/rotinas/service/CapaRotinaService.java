package com.fabioluisaf.alongamentos.rotinas.service;

import com.fabioluisaf.alongamentos.rotinas.exception.CapaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.exception.RotinaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.model.CapaRotina;
import com.fabioluisaf.alongamentos.rotinas.model.Rotina;
import com.fabioluisaf.alongamentos.rotinas.repository.CapaRotinaRepository;
import com.fabioluisaf.alongamentos.rotinas.repository.RotinaRepository;
import com.fabioluisaf.alongamentos.shared.imagens.ImagemEnviada;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CapaRotinaService {

  private final RotinaRepository rotinaRepository;
  private final CapaRotinaRepository capaRepository;
  private final Clock relogio;

  public CapaRotina buscarFoto(UUID rotinaId) {
    exigir(rotinaId);

    return capaRepository.findById(rotinaId).orElseThrow(CapaNaoEncontradaException::new);
  }

  @Transactional
  public void usarFoto(UUID rotinaId, MultipartFile arquivo) {
    final var rotina = exigir(rotinaId);
    final var imagem = ImagemEnviada.de(arquivo);

    capaRepository
        .findById(rotinaId)
        .ifPresentOrElse(
            capa -> capa.substituir(imagem.conteudo(), imagem.tipo()),
            () -> capaRepository.save(new CapaRotina(rotinaId, imagem.conteudo(), imagem.tipo())));
    rotina.usarFoto(relogio.millis());
  }

  @Transactional
  public void usarIcone(UUID rotinaId, String icone) {
    final var rotina = exigir(rotinaId);

    capaRepository.deleteById(rotinaId);
    rotina.usarIcone(icone);
  }

  @Transactional
  public void removerCapa(UUID rotinaId) {
    final var rotina = exigir(rotinaId);

    capaRepository.deleteById(rotinaId);
    rotina.removerCapa();
  }

  private Rotina exigir(UUID rotinaId) {
    return rotinaRepository.findById(rotinaId).orElseThrow(RotinaNaoEncontradaException::new);
  }
}
