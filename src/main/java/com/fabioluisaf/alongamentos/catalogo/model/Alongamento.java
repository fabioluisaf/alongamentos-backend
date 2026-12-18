package com.fabioluisaf.alongamentos.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "alongamentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Alongamento {

  @Id
  @Column(length = 60)
  private String codigo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private AreaCorporal area;

  @Column(nullable = false)
  private int posicao;

  @Column(nullable = false, length = 100)
  private String nome;

  @Column(nullable = false, columnDefinition = "text")
  private String descricao;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Medida medida;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Lados lados;

  @Column(nullable = false)
  private int meta;

  public Alongamento(String codigo, AreaCorporal area, int posicao, DadosAlongamento dados) {
    this.codigo = codigo;
    this.area = area;
    this.posicao = posicao;
    this.nome = dados.nome();
    this.descricao = dados.descricao();
    this.medida = dados.medida();
    this.lados = dados.lados();
    this.meta = dados.meta();
  }

  public DadosAlongamento dados() {
    return new DadosAlongamento(nome, descricao, medida, lados, meta);
  }

  @Override
  public boolean equals(Object objeto) {
    if (this == objeto) {
      return true;
    }

    return objeto instanceof Alongamento outro && codigo != null && codigo.equals(outro.codigo);
  }

  @Override
  public int hashCode() {
    return Alongamento.class.hashCode();
  }
}
