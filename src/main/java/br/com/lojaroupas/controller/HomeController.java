package br.com.lojaroupas.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.lojaroupas.model.Categoria;
import br.com.lojaroupas.service.CatalogoService;
import br.com.lojaroupas.service.SqlAuditService;

@Controller
public class HomeController {

    private final CatalogoService catalogoService;
    private final SqlAuditService sqlAuditService;

    public HomeController(CatalogoService catalogoService, SqlAuditService sqlAuditService) {
        this.catalogoService = catalogoService;
        this.sqlAuditService = sqlAuditService;
    }

    @GetMapping({"/", "/catalogo"})
    public String index(@RequestParam(required = false) String busca,
                        @RequestParam(required = false) Long categoria,
                        @RequestParam(required = false) String tamanho,
                        @RequestParam(required = false) String cor,
                        @RequestParam(required = false) String marca,
                        @RequestParam(required = false) BigDecimal precoMin,
                        @RequestParam(required = false) BigDecimal precoMax,
                        @RequestParam(required = false) String ordenar,
                        Model model) {

        model.addAttribute("produtos", catalogoService.filtrarProdutos(
                busca, categoria, tamanho, cor, marca, precoMin, precoMax, ordenar));

        sqlAuditService.registrar("SELECT",
                montarSqlBusca(busca, categoria, tamanho, cor, marca, precoMin, precoMax, ordenar));

        model.addAttribute("categorias", catalogoService.listarCategorias());
        model.addAttribute("tamanhos", catalogoService.listarTamanhosDisponiveis());
        model.addAttribute("cores", catalogoService.listarCoresDisponiveis());
        model.addAttribute("marcas", catalogoService.listarMarcasDisponiveis());

        model.addAttribute("busca", busca);
        model.addAttribute("categoriaSelecionada", categoria);
        model.addAttribute("tamanhoSelecionado", tamanho);
        model.addAttribute("corSelecionada", cor);
        model.addAttribute("marcaSelecionada", marca);
        model.addAttribute("precoMin", precoMin);
        model.addAttribute("precoMax", precoMax);
        model.addAttribute("ordenar", ordenar);

        return "index";
    }

    @GetMapping("/produto/{id}")
    public String detalheProduto(@PathVariable Long id, Model model) {
        model.addAttribute("produto", catalogoService.buscarProdutoPorId(id));
        sqlAuditService.registrar("SELECT",
                "SELECT *\nFROM produto\nWHERE cod_produto = " + id + ";");
        return "produto-detalhe";
    }

    @GetMapping("/login")
    public String exibirLogin() {
        return "login";
    }

    private String montarSqlBusca(String busca, Long categoria, String tamanho, String cor,
                                  String marca, BigDecimal precoMin, BigDecimal precoMax, String ordenar) {
        StringBuilder sql = new StringBuilder();
        boolean temVariacao = (tamanho != null && !tamanho.isBlank()) || (cor != null && !cor.isBlank());
        boolean temDistinct = categoria != null || temVariacao;

        sql.append(temDistinct ? "SELECT DISTINCT p.*\n" : "SELECT p.*\n");
        sql.append("FROM produto p");

        if (categoria != null) {
            sql.append("\nJOIN produto_pertence_categoria pc ON pc.cod_produto = p.cod_produto");
            sql.append("\nJOIN categoria c ON c.cod_categoria = pc.cod_categoria");
        }
        if (temVariacao) {
            sql.append("\nJOIN variacao_produto v ON v.cod_produto = p.cod_produto");
        }

        List<String> condicoes = new ArrayList<>();
        if (busca != null && !busca.isBlank()) {
            condicoes.add("p.nome ILIKE " + SqlAuditService.valorSql("%" + busca.trim() + "%"));
        }
        if (categoria != null) {
            Categoria cat = catalogoService.buscarCategoriaPorId(categoria);
            condicoes.add("c.nome = " + SqlAuditService.valorSql(cat.getNome()));
        }
        if (tamanho != null && !tamanho.isBlank()) {
            condicoes.add("v.tamanho = " + SqlAuditService.valorSql(tamanho.trim()));
        }
        if (cor != null && !cor.isBlank()) {
            condicoes.add("v.cor = " + SqlAuditService.valorSql(cor.trim()));
        }
        if (marca != null && !marca.isBlank()) {
            condicoes.add("p.marca = " + SqlAuditService.valorSql(marca.trim()));
        }
        if (precoMin != null) {
            condicoes.add("p.preco >= " + precoMin);
        }
        if (precoMax != null) {
            condicoes.add("p.preco <= " + precoMax);
        }

        if (!condicoes.isEmpty()) {
            sql.append("\nWHERE ").append(String.join("\n  AND ", condicoes));
        }

        if ("preco_asc".equals(ordenar)) {
            sql.append("\nORDER BY p.preco ASC");
        } else if ("preco_desc".equals(ordenar)) {
            sql.append("\nORDER BY p.preco DESC");
        } else if ("nome_asc".equals(ordenar)) {
            sql.append("\nORDER BY p.nome ASC");
        }

        sql.append(";");
        return sql.toString();
    }
}
