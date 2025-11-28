package br.com.SystemPEG.SystemPEG.controller;

import br.com.SystemPEG.SystemPEG.model.Venda;
import br.com.SystemPEG.SystemPEG.model.ItemVenda;
import br.com.SystemPEG.SystemPEG.repository.VendaRepository;
import br.com.SystemPEG.SystemPEG.repository.ProdutoRepository;
import br.com.SystemPEG.SystemPEG.model.Produto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.util.ArrayList;

@Controller
@RequestMapping("/venda")
public class VendaController {

    @Autowired
    private VendaRepository vr;

    @Autowired
    private ProdutoRepository pr; // Para buscar o preço do produto no estoque

    // --- 1. ABRIR NOVA VENDA (Tela Inicial) ---
    @GetMapping("/nova")
    public ModelAndView iniciarVenda(HttpSession session) {
        // Usa a sessão para manter o "carrinho" (lista de itens)
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");
	        
        if (vendaAtual == null) {
            vendaAtual = new Venda();
            vendaAtual.setItens(new ArrayList<>());
            session.setAttribute("vendaAtual", vendaAtual);
        }

        ModelAndView mv = new ModelAndView("venda/formVenda");
        // Adiciona a Venda atual para exibir os itens e o total
        mv.addObject("venda", vendaAtual); 
        // Adiciona um ItemVenda vazio para o formulário de adicionar novo produto
        mv.addObject("item", new ItemVenda()); 
        return mv;
    }

    // --- 2. ADICIONAR PRODUTO À VENDA (Lógica da tela) ---
    // Simula a adição de um produto ao "carrinho" (Venda na sessão)
    @PostMapping("/adicionarItem")
    public String adicionarItem(
        @RequestParam("codigoProduto") String codigoProduto, 
        @RequestParam("quantidade") Integer quantidade, 
        HttpSession session,
        RedirectAttributes attributes) 
    {
        // 1. Busca a Venda atual da sessão
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");
        if (vendaAtual == null) {
            return "redirect:/venda/nova"; // Reinicia se a sessão expirou
        }

        // 2. Busca o Produto no estoque para obter o preço e validar
        Produto produto = pr.findById(codigoProduto).orElse(null);
        if (produto == null || produto.getQuantidade() < quantidade) {
            attributes.addFlashAttribute("mensagem", "Produto não encontrado ou estoque insuficiente!");
            return "redirect:/venda/nova"; 
        }

        // 3. Cria o ItemVenda
        ItemVenda novoItem = new ItemVenda();
        novoItem.setProduto(produto);
        novoItem.setQuantidade(quantidade);
        novoItem.setPrecoUnitarioVenda(produto.getPrecoUnitario()); // Pega o preço de estoque
        novoItem.calcularSubtotal();
	        
        // 4. Adiciona o ItemVenda à lista da Venda
        novoItem.setVenda(vendaAtual); // Associa o item à venda (apenas para a estrutura)
        vendaAtual.getItens().add(novoItem); 
	        
        // 5. ATUALIZA O TOTAL DA VENDA
        vendaAtual.calcularValorTotal(); 
	        
        attributes.addFlashAttribute("mensagem", "Item adicionado. Total: R$ " + vendaAtual.getValorTotal());
	        
        return "redirect:/venda/nova";
    }
	    
    // --- 3. FINALIZAR VENDA (Botão Confirmar) ---
    @PostMapping("/confirmar")
    public String confirmarVenda(HttpSession session, RedirectAttributes attributes) {
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");

        if (vendaAtual == null || vendaAtual.getItens().isEmpty()) {
            attributes.addFlashAttribute("mensagem", "A venda está vazia!");
            return "redirect:/venda/nova";
        }
	        
        // 1. Persistir (Salvar) a Venda e seus Itens
        vr.save(vendaAtual);
	        
        // 2. Lógica de baixa de estoque (Não implementada aqui, mas essencial)
        // 1. Persistir (Salvar) a Venda e seus Itens
        vr.save(vendaAtual);

        // --- 2. Lógica de BAIXA DE ESTOQUE ---
        for (ItemVenda item : vendaAtual.getItens()) {
            Produto produtoNoBanco = item.getProduto();
            
            // Subtrai a quantidade vendida do estoque atual
            int novaQuantidade = produtoNoBanco.getQuantidade() - item.getQuantidade();
            produtoNoBanco.setQuantidade(novaQuantidade);
            
            // Atualiza o produto no banco de dados
            pr.save(produtoNoBanco);
        }
        
        // 3. Limpar a sessão
        session.removeAttribute("vendaAtual");    
        
        // 3. Limpar a sessão
        session.removeAttribute("vendaAtual");
	        
        attributes.addFlashAttribute("mensagem", "Venda finalizada com sucesso! Total: R$ " + vendaAtual.getValorTotal());
        return "redirect:/"; // Redireciona para a home ou lista de vendas
    }

    // --- 4. CANCELAR VENDA (Botão Cancelar) ---
    @GetMapping("/cancelar")
    public String cancelarVenda(HttpSession session, RedirectAttributes attributes) {
        session.removeAttribute("vendaAtual");
        attributes.addFlashAttribute("mensagem", "Venda cancelada.");
        return "redirect:/";
    }
	
}
