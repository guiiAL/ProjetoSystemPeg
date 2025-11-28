package br.com.SystemPEG.SystemPEG.repository;

import br.com.SystemPEG.SystemPEG.model.ItemVenda;
import br.com.SystemPEG.SystemPEG.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {
    
    // O JpaRepository recebe:
    // 1. ItemVenda: A entidade que o Repository irá gerenciar.
    // 2. Long: O tipo da chave primária (ID) da entidade ItemVenda (idItemVenda é Long).

    // Método customizado que pode ser útil:
    // Buscar todos os itens que pertencem a uma Venda específica.
    List<ItemVenda> findByVenda(Venda venda);
}