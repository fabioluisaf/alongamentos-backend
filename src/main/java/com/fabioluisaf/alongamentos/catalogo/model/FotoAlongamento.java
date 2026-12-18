package com.fabioluisaf.alongamentos.catalogo.model;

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
@Table(name = "fotos_alongamentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FotoAlongamento {

  @Id
  @Column(name = "personalizacao_id")
  private UUID personalizacaoId;

  @TenantId
  @Column(name = "usuario_id", nullable = false, updatable = false)
  private UUID usuarioId;

  @Column(nullable = false, length = ImagemEnviada.TAMANHO_MAXIMO)
  private byte[] conteudo;

  @Column(nullable = false, length = 100)
  private String tipo;

  public FotoAlongamento(UUID personalizacaoId, ImagemEnviada imagem) {
    this.personalizacaoId = personalizacaoId;
    substituir(imagem);
  }

  public void substituir(ImagemEnviada imagem) {
    conteudo = imagem.conteudo();
    tipo = imagem.tipo();
  }
}
