package br.com.SystemPEG.SystemPEG.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "item_venda")
public class ItemVenda implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_venda")
    private Long idItemVenda;

    @ManyToOne
    @JoinColumn(name = "id_venda", nullable = false) // FK correta para Venda
    private Venda venda;

    @ManyToOne
    @JoinColumn(name = "codigo", nullable = false) // FK correta para Produto
    private Produto produto;

    private Integer quantidade;

    private BigDecimal precoUnitario;

    private BigDecimal subtotal;

    public void calcularSubtotal() {
        this.subtotal = this.precoUnitario.multiply(new BigDecimal(this.quantidade));
    }

    public BigDecimal getSubtotal() { return subtotal; }

    // Getters e Setters
    public Long getIdItemVenda() { return idItemVenda; }
    public void setIdItemVenda(Long idItemVenda) { this.idItemVenda = idItemVenda; }

    public Venda getVenda() { return venda; }
    public void setVenda(Venda venda) { this.venda = venda; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoUnitarioVenda() { return precoUnitario; }
    public void setPrecoUnitarioVenda(BigDecimal precoUnitarioVenda) { this.precoUnitario = precoUnitarioVenda; }

    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
