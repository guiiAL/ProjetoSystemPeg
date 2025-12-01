package br.com.SystemPEG.SystemPEG.controller;

import br.com.SystemPEG.SystemPEG.model.Venda;
import br.com.SystemPEG.SystemPEG.model.ItemVenda;
import br.com.SystemPEG.SystemPEG.model.Produto;
import br.com.SystemPEG.SystemPEG.repository.VendaRepository;
import br.com.SystemPEG.SystemPEG.repository.ProdutoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;

@Controller
@RequestMapping("/telaVenda")
public class VendaController {

    private final VendaRepository vr;
    private final ProdutoRepository pr;

    @Autowired
    public VendaController(VendaRepository vr, ProdutoRepository pr) {
        this.vr = vr;
        this.pr = pr;
    }

    @GetMapping("/nova")
    public ModelAndView iniciarVenda(HttpSession session) {
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");
        if (vendaAtual == null) {
            vendaAtual = new Venda();
            vendaAtual.setItens(new ArrayList<>());
            session.setAttribute("vendaAtual", vendaAtual);
        }
        ModelAndView mv = new ModelAndView("venda/telaVenda");
        mv.addObject("venda", vendaAtual);
        mv.addObject("item", new ItemVenda());
        return mv;
    }

    @PostMapping("/adicionarItem")
    public String adicionarItem(@RequestParam("codigoProduto") String codigoProduto,
                                @RequestParam("quantidade") Integer quantidade,
                                HttpSession session,
                                RedirectAttributes attributes) {
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");
        if (vendaAtual == null) {
            return "redirect:/venda/nova";
        }

        Produto produto = pr.findById(codigoProduto).orElse(null);
        if (produto == null || produto.getQuantidade() < quantidade) {
            attributes.addFlashAttribute("mensagem", "Produto não encontrado ou estoque insuficiente!");
            return "redirect:/venda/nova";
        }

        ItemVenda novoItem = new ItemVenda();
        novoItem.setProduto(produto);
        novoItem.setQuantidade(quantidade);
        novoItem.setPrecoUnitarioVenda(produto.getPrecoUnitario());
        novoItem.calcularSubtotal();

        novoItem.setVenda(vendaAtual);
        vendaAtual.getItens().add(novoItem);

        vendaAtual.calcularValorTotal();

        attributes.addFlashAttribute("mensagem", "Item adicionado. Total: R$ " + vendaAtual.getValorTotal());
        return "redirect:/venda/nova";
    }

    @PostMapping("/confirmar")
    public String confirmarVenda(HttpSession session, RedirectAttributes attributes) {
        Venda vendaAtual = (Venda) session.getAttribute("vendaAtual");

        if (vendaAtual == null || vendaAtual.getItens().isEmpty()) {
            attributes.addFlashAttribute("mensagem", "A venda está vazia!");
            return "redirect:/venda/nova";
        }

        // Persistir a venda
        vr.save(vendaAtual);

        // Baixa de estoque
        for (ItemVenda item : vendaAtual.getItens()) {
            Produto produtoNoBanco = item.getProduto();
            int novaQuantidade = produtoNoBanco.getQuantidade() - item.getQuantidade();
            produtoNoBanco.setQuantidade(novaQuantidade);
            pr.save(produtoNoBanco);
        }

        // Limpar sessão
        session.removeAttribute("vendaAtual");

        attributes.addFlashAttribute("mensagem", "Venda finalizada com sucesso! Total: R$ " + vendaAtual.getValorTotal());
        return "redirect:/";
    }

    @GetMapping("/cancelar")
    public String cancelarVenda(HttpSession session, RedirectAttributes attributes) {
        session.removeAttribute("vendaAtual");
        attributes.addFlashAttribute("mensagem", "Venda cancelada.");
        return "redirect:/";
    }
}
