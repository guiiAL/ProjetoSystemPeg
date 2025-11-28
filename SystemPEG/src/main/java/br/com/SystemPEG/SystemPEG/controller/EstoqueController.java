package br.com.SystemPEG.SystemPEG.controller;

import br.com.SystemPEG.SystemPEG.model.Produto;
import br.com.SystemPEG.SystemPEG.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;

@Controller
public class EstoqueController {

    // Injeção do Repository para acesso aos dados do Produto
    @Autowired
    private ProdutoRepository pr; // pr = Produto Repository

    // --- 1. LISTAR ESTOQUE (Tela Principal) ---
    @GetMapping("/estoque")
    public ModelAndView listaProdutos() {
        // Mapeia para a tela de lista de estoque
        ModelAndView mv = new ModelAndView("estoque/listaEstoque"); 
        // Busca todos os produtos no banco e adiciona ao Model
        Iterable<Produto> produtos = pr.findAll();
        mv.addObject("produtos", produtos);
        return mv;
    }

    // --- 2. ADICIONAR PRODUTO (Formulário) ---
    @GetMapping("/adicionarProduto")
    public ModelAndView formProduto() {
        // Mapeia para o formulário de cadastro/edição (reutilizado)
        ModelAndView mv = new ModelAndView("estoque/formProduto");
        // Inicializa um novo objeto Produto para o formulário
        mv.addObject("produto", new Produto()); 
        return mv;
    }

    // --- 3. SALVAR PRODUTO (POST) ---
    @RequestMapping(value = "/adicionarProduto", method = RequestMethod.POST)
    public String salvar(@Valid Produto produto, BindingResult result, RedirectAttributes attributes) {
        // Verifica se houve erros de validação na entidade Produto
        if (result.hasErrors()) {
            attributes.addFlashAttribute("mensagem", "Verifique os campos obrigatórios e formato!");
            return "redirect:/adicionarProduto";
        }
        
        // Salva (ou atualiza, se tiver ID) o produto no banco
        pr.save(produto); 
        attributes.addFlashAttribute("mensagem", "Produto salvo com sucesso!");
        
        // Redireciona para a lista de estoque após salvar
        return "redirect:/estoque"; 
    }

    // --- 4. ALTERAR PRODUTO (Edição) ---
    @GetMapping("/estoque/{codigo}/alterar")
    public ModelAndView editar(@PathVariable("codigo") String codigo) {
        // Busca o produto pelo Código (assumindo que seja o ID/Chave)
        Produto produto = pr.findById(codigo) 
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado! Código: " + codigo));

        // Retorna o formulário preenchido com os dados do Produto
        ModelAndView mv = new ModelAndView("estoque/formProduto");
        mv.addObject("produto", produto);
        return mv;
    }

    // --- 5. EXCLUIR PRODUTO ---
    // Mapeamento simples para exclusão por ID/Código
    @GetMapping("/estoque/{codigo}/excluir")
    public String excluir(@PathVariable("codigo") String codigo, RedirectAttributes attributes) {
        
        // Busca o produto para garantir que existe
        Produto produto = pr.findById(codigo)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado para exclusão! Código: " + codigo));

        // Deleta o produto
        pr.delete(produto);

        attributes.addFlashAttribute("mensagem", "Produto excluído com sucesso!");
        
        // Redireciona para a lista de estoque
        return "redirect:/estoque"; 
    }
}