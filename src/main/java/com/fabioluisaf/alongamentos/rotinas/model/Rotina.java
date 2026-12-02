package com.fabioluisaf.alongamentos.rotinas.model;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.BatchSize;

import com.fabioluisaf.alongamentos.usuarios.model.EntidadeDoUsuario;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rotinas")
@Getter
@Setter
@NoArgsConstructor
public class Rotina extends EntidadeDoUsuario {

	@Column(nullable = false, length = 100)
	private String nome;

	@ElementCollection
	@CollectionTable(name = "itens_rotinas", joinColumns = @JoinColumn(name = "rotina_id"))
	@OrderColumn(name = "posicao")
	@BatchSize(size = 100)
	private List<ItemRotina> itens = new ArrayList<>();

	public void substituirItens(List<ItemRotina> novosItens) {
		itens.clear();
		itens.addAll(novosItens);
	}
}
