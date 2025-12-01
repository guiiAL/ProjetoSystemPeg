package br.com.SystemPEG.SystemPEG.repository;

import br.com.SystemPEG.SystemPEG.model.Venda;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
	
	@Repository
	public interface VendaRepository extends JpaRepository<Venda, Long> {
	    
	    // O JpaRepository recebe dois parâmetros:
	    // 1. Venda: A entidade que o Repository irá gerenciar.
	    // 2. Long: O tipo da chave primária (ID) da entidade Venda (idVenda é Long).

	    // --- Métodos customizados (opcional) ---
	    
	    // Exemplo: Buscar todas as vendas em uma determinada data
	    List<Venda> findByDataVendaBetween(LocalDateTime inicio, LocalDateTime fim);
	    
	    // Exemplo: Buscar vendas com valor total maior que um valor específico
	    // List<Venda> findByValorTotalGreaterThan(BigDecimal valor);
	}
