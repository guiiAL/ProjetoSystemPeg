package br.com.SystemPEG.SystemPEG.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Venda implements Serializable{
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenda;

    // Campo para armazenar a data e hora da venda
    private LocalDateTime dataVenda = LocalDateTime.now();

    // O valor total da venda. É calculado com base nos ItensVenda.
    private BigDecimal valorTotal = BigDecimal.ZERO; 
    
    // Relacionamento One-to-Many: Uma Venda tem muitos ItensVenda.
    // O CascadeType.ALL garante que ao salvar/deletar a Venda, os itens também sejam tratados.
    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenda> itens;

    // --- Métodos de Negócio ---

    // Método para calcular o valor total da venda, somando o subtotal de cada item.
    public void calcularValorTotal() {
        this.valorTotal = this.itens.stream()
            .map(ItemVenda::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Getters and Setters (Omitidos para brevidade)
    
    // Exemplo do Getter de valorTotal:
    public BigDecimal getValorTotal() {
        return valorTotal;
    }

	public Long getIdVenda() {
		return idVenda;
	}

	public void setIdVenda(Long idVenda) {
		this.idVenda = idVenda;
	}

	public LocalDateTime getDataVenda() {
		return dataVenda;
	}

	public void setDataVenda(LocalDateTime dataVenda) {
		this.dataVenda = dataVenda;
	}

	public List<ItemVenda> getItens() {
		return itens;
	}

	public void setItens(List<ItemVenda> itens) {
		this.itens = itens;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}
    
    

}
