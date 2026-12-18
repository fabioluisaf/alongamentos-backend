package com.fabioluisaf.alongamentos.rotinas.model;

import com.fabioluisaf.alongamentos.catalogo.model.Lados;
import com.fabioluisaf.alongamentos.catalogo.model.Medida;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ItemRotina {

  @Column(name = "alongamento_codigo", nullable = false, length = 60)
  private String alongamentoCodigo;

  private Integer meta;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Medida medida;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Lados lados;

  public ItemRotina(String alongamentoCodigo, Integer meta) {
    this(alongamentoCodigo, meta, null, null);
  }

  public ItemRotina(String alongamentoCodigo, Integer meta, Medida medida) {
    this(alongamentoCodigo, meta, medida, null);
  }
}
