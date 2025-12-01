package br.com.SystemPEG.SystemPEG.controller;

import br.com.SystemPEG.SystemPEG.model.Produto;
import br.com.SystemPEG.SystemPEG.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;

@Controller
public class EstoqueController {

    private final ProdutoRepository pr;

    @Autowired
    public EstoqueController(ProdutoRepository pr) {
        this.pr = pr;
    }

    @GetMapping("/telaInicial")
    public ModelAndView listaProdutos() {
        ModelAndView mv = new ModelAndView("telaInicial");
        Iterable<Produto> produtos = pr.findAll();
        mv.addObject("produtos", produtos);
        return mv;
    }

    @GetMapping("/adicionarProduto")
    public ModelAndView formAdicionar() {
        ModelAndView mv = new ModelAndView("telaAdicionar");
        mv.addObject("produto", new Produto());
        return mv;
    }

    @PostMapping("/adicionarProduto")
    public String salvarNovo(@Valid Produto produto, BindingResult result, RedirectAttributes attributes) {
        if (result.hasErrors()) {
            attributes.addFlashAttribute("mensagem", "Verifique os campos!");
            return "redirect:/adicionarProduto";
        }
        pr.save(produto);
        attributes.addFlashAttribute("mensagem", "Produto salvo com sucesso!");
        return "redirect:/estoque";
    }

    @GetMapping("/estoque/{codigo}/alterar")
    public ModelAndView formAlterar(@PathVariable("codigo") String codigo) {
        Produto produto = pr.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + codigo));
        ModelAndView mv = new ModelAndView("telaAlterar");
        mv.addObject("produto", produto);
        return mv;
    }

    @PostMapping("/alterarProduto")
    public String salvarAlteracao(@Valid Produto produto, BindingResult result, RedirectAttributes attributes) {
        if (result.hasErrors()) {
            attributes.addFlashAttribute("mensagem", "Erro ao alterar verifique os campos!");
            return "redirect:/estoque" + produto.getCodigo() + "/alterar";
        }
        pr.save(produto);
        attributes.addFlashAttribute("mensagem", "Produto alterado com sucesso!");
        return "redirect:/telaInicial";
    }

    @GetMapping("/estoque/{codigo}/excluir")
    public ModelAndView formExcluir(@PathVariable("codigo") String codigo) {
        Produto produto = pr.findById(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + codigo));
        ModelAndView mv = new ModelAndView("telaExcluir");
        mv.addObject("produto", produto);
        return mv;
    }

    @PostMapping("/excluirProduto.html")
    public String excluirProduto(String codigo, RedirectAttributes attributes) {
        Produto produto = pr.findById(codigo).orElse(null);
        if (produto != null) {
            pr.delete(produto);
            attributes.addFlashAttribute("mensagem", "Produto excluído com sucesso!");
        }
        return "redirect:/telaInicial";
    }
}
