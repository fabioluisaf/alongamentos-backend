package com.fabioluisaf.alongamentos.rotinas.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fabioluisaf.alongamentos.rotinas.exception.CapaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.exception.RotinaNaoEncontradaException;
import com.fabioluisaf.alongamentos.rotinas.model.CapaRotina;
import com.fabioluisaf.alongamentos.rotinas.model.Rotina;
import com.fabioluisaf.alongamentos.rotinas.repository.CapaRotinaRepository;
import com.fabioluisaf.alongamentos.rotinas.repository.RotinaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

class CapaRotinaServiceTest {

  private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

  private static final long AGORA = 1_765_000_000_000L;

  private final UUID id = UUID.randomUUID();

  private RotinaRepository rotinaRepository;
  private CapaRotinaRepository capaRepository;
  private CapaRotinaService service;
  private Rotina rotina;

  @BeforeEach
  void configurar() {
    rotinaRepository = mock(RotinaRepository.class);
    capaRepository = mock(CapaRotinaRepository.class);
    service =
        new CapaRotinaService(
            rotinaRepository,
            capaRepository,
            Clock.fixed(Instant.ofEpochMilli(AGORA), ZoneOffset.UTC));
    rotina = new Rotina();
    when(rotinaRepository.findById(id)).thenReturn(Optional.of(rotina));
  }

  @Test
  void usarFotoCriaACapaETiraOIcone() {
    rotina.usarIcone("sol");
    when(capaRepository.findById(id)).thenReturn(Optional.empty());

    service.usarFoto(id, arquivo());

    final var capa = ArgumentCaptor.forClass(CapaRotina.class);
    verify(capaRepository).save(capa.capture());
    assertEquals(id, capa.getValue().getRotinaId());
    assertArrayEquals(JPEG, capa.getValue().getConteudo());
    assertEquals("image/jpeg", capa.getValue().getTipo());
    assertNull(rotina.getIcone());
    assertEquals(AGORA, rotina.getCapaVersao());
  }

  @Test
  void usarFotoSubstituiACapaQueJaExiste() {
    final var antiga = new CapaRotina(id, new byte[] {1}, "image/png");

    when(capaRepository.findById(id)).thenReturn(Optional.of(antiga));

    service.usarFoto(id, arquivo());

    assertArrayEquals(JPEG, antiga.getConteudo());
    assertEquals("image/jpeg", antiga.getTipo());
    verify(capaRepository, never()).save(any());
  }

  @Test
  void usarIconeApagaAFoto() {
    rotina.usarFoto(AGORA);

    service.usarIcone(id, "lua");

    verify(capaRepository).deleteById(id);
    assertEquals("lua", rotina.getIcone());
    assertNull(rotina.getCapaVersao());
  }

  @Test
  void removerCapaApagaFotoEIcone() {
    rotina.usarIcone("sol");

    service.removerCapa(id);

    verify(capaRepository).deleteById(id);
    assertNull(rotina.getIcone());
    assertNull(rotina.getCapaVersao());
  }

  @Test
  void buscarFotoExigeRotinaECapa() {
    final var capa = new CapaRotina(id, JPEG, "image/jpeg");
    final var outra = UUID.randomUUID();

    assertThrows(CapaNaoEncontradaException.class, () -> service.buscarFoto(id));

    when(capaRepository.findById(id)).thenReturn(Optional.of(capa));

    assertSame(capa, service.buscarFoto(id));
    assertThrows(RotinaNaoEncontradaException.class, () -> service.buscarFoto(outra));
  }

  @Test
  void naoMexeNaCapaDeRotinaInexistente() {
    final var outra = UUID.randomUUID();

    assertThrows(RotinaNaoEncontradaException.class, () -> service.usarFoto(outra, arquivo()));
    assertThrows(RotinaNaoEncontradaException.class, () -> service.usarIcone(outra, "sol"));
    assertThrows(RotinaNaoEncontradaException.class, () -> service.removerCapa(outra));
    verifyNoInteractions(capaRepository);
  }

  private static MockMultipartFile arquivo() {
    return new MockMultipartFile("arquivo", "capa.jpg", "image/jpeg", JPEG);
  }
}
