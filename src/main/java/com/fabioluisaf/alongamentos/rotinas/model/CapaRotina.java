package com.fabioluisaf.alongamentos.rotinas.model;

import com.fabioluisaf.alongamentos.shared.imagens.ImagemEnviada;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.TenantId;

@Entity
@Table(name = "capas_rotinas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CapaRotina {

  @Id
  @Column(name = "rotina_id")
  private UUID rotinaId;

  @TenantId
  @Column(name = "usuario_id", nullable = false, updatable = false)
  private UUID usuarioId;

  @Column(nullable = false, length = ImagemEnviada.TAMANHO_MAXIMO)
  private byte[] conteudo;

  @Column(nullable = false, length = 100)
  private String tipo;

  public CapaRotina(UUID rotinaId, byte[] conteudo, String tipo) {
    this.rotinaId = rotinaId;
    substituir(conteudo, tipo);
  }

  public void substituir(byte[] conteudo, String tipo) {
    this.conteudo = conteudo;
    this.tipo = tipo;
  }
}
