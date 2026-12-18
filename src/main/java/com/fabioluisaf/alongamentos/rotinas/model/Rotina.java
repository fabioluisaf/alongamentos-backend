package com.fabioluisaf.alongamentos.rotinas.model;

import com.fabioluisaf.alongamentos.usuarios.model.EntidadeDoUsuario;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "rotinas")
@Getter
@NoArgsConstructor
public class Rotina extends EntidadeDoUsuario {

  @Column(nullable = false, length = 100)
  private String nome;

  @ElementCollection
  @CollectionTable(name = "itens_rotinas", joinColumns = @JoinColumn(name = "rotina_id"))
  @OrderColumn(name = "posicao")
  @BatchSize(size = 100)
  private List<ItemRotina> itens = new ArrayList<>();

  @Column(length = 40)
  private String icone;

  @Column(name = "capa_versao")
  private Long capaVersao;

  public void renomear(String novoNome) {
    nome = novoNome;
  }

  public void usarFoto(long versao) {
    icone = null;
    capaVersao = versao;
  }

  public void usarIcone(String novoIcone) {
    icone = novoIcone;
    capaVersao = null;
  }

  public void removerCapa() {
    icone = null;
    capaVersao = null;
  }

  public void substituirItens(List<ItemRotina> novosItens) {
    itens.clear();
    itens.addAll(novosItens);
  }
}
