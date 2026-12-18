package com.fabioluisaf.alongamentos.catalogo.model;

import com.fabioluisaf.alongamentos.usuarios.model.EntidadeDoUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "personalizacoes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Personalizacao extends EntidadeDoUsuario {

  @Column(name = "alongamento_codigo", nullable = false, updatable = false, length = 60)
  private String alongamentoCodigo;

  @Column(length = 100)
  private String nome;

  @Column(columnDefinition = "text")
  private String descricao;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Medida medida;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Lados lados;

  private Integer meta;

  @Column(name = "foto_versao")
  private Long fotoVersao;

  public Personalizacao(String alongamentoCodigo) {
    this.alongamentoCodigo = alongamentoCodigo;
  }

  public void definir(DadosAlongamento base, DadosAlongamento desejado) {
    nome = diferenca(base.nome(), desejado.nome());
    descricao = diferenca(base.descricao(), desejado.descricao());
    medida = diferenca(base.medida(), desejado.medida());
    lados = diferenca(base.lados(), desejado.lados());
    meta = diferenca(base.meta(), desejado.meta());
  }

  public boolean vazia() {
    return nome == null
        && descricao == null
        && medida == null
        && lados == null
        && meta == null
        && fotoVersao == null;
  }

  public void usarFoto(long versao) {
    fotoVersao = versao;
  }

  public void removerFoto() {
    fotoVersao = null;
  }

  public DadosAlongamento aplicarEm(DadosAlongamento base) {
    return new DadosAlongamento(
        Objects.requireNonNullElse(nome, base.nome()),
        Objects.requireNonNullElse(descricao, base.descricao()),
        Objects.requireNonNullElse(medida, base.medida()),
        Objects.requireNonNullElse(lados, base.lados()),
        Objects.requireNonNullElse(meta, base.meta()));
  }

  private static <T> T diferenca(T base, T desejado) {
    return Objects.equals(base, desejado) ? null : desejado;
  }
}
