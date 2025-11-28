package br.com.SystemPEG.SystemPEG.repository;

import br.com.SystemPEG.SystemPEG.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, String>{
	List<Produto> findBycodigo(String codigo);
}
