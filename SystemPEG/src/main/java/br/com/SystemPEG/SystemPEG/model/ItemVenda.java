package br.com.SystemPEG.SystemPEG.model;

import br.com.SystemPEG.SystemPEG.model.Produto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

import java.io.Serializable;
import java.math.BigDecimal;

public class ItemVenda implements Serializable{
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItemVenda;
    
    // Relacionamento Many-to-One: Muitos ItensVenda pertencem a uma Venda.
    @ManyToOne
    @JoinColumn(name = "venda_id")
    private Venda venda;

    // O produto referenciado. Pode ser um ManyToOne ou apenas o ID/código.
    // Dependendo do seu sistema, pode ser melhor armazenar apenas o código e o nome.
    @ManyToOne
    @JoinColumn(name = "produto_codigo")
    private Produto produto; 

    private Integer quantidade;
    
    // O preço unitário NO MOMENTO DA VENDA (importante para o histórico).
    private BigDecimal precoUnitario;

    // Subtotal = quantidade * precoUnitarioVenda
    private BigDecimal subtotal;

    // --- Métodos de Negócio ---
    
    public void calcularSubtotal() {
        this.subtotal = this.precoUnitario.multiply(new BigDecimal(this.quantidade));
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }

	public Long getIdItemVenda() {
		return idItemVenda;
	}

	public void setIdItemVenda(Long idItemVenda) {
		this.idItemVenda = idItemVenda;
	}

	public Venda getVenda() {
		return venda;
	}

	public void setVenda(Venda venda) {
		this.venda = venda;
	}

	public Produto getProduto() {
		return produto;
	}

	public void setProduto(Produto produto) {
		this.produto = produto;
	}

	public Integer getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(Integer quantidade) {
		this.quantidade = quantidade;
	}

	public BigDecimal getPrecoUnitarioVenda() {
		return precoUnitario;
	}

	public void setPrecoUnitarioVenda(BigDecimal precoUnitarioVenda) {
		this.precoUnitario = precoUnitarioVenda;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
    
    

}
