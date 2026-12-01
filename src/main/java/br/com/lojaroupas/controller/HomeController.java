package br.com.lojaroupas.controller;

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
                        Model model) {

        if (busca != null && !busca.isBlank()) {
            model.addAttribute("produtos", catalogoService.buscarPorNome(busca));
            sqlAuditService.registrar("SELECT",
                    "SELECT *\nFROM produto\nWHERE nome ILIKE " + SqlAuditService.valorSql("%" + busca.trim() + "%") + ";");
        } else if (categoria != null) {
            model.addAttribute("produtos", catalogoService.listarPorCategoria(categoria));
            Categoria cat = catalogoService.buscarCategoriaPorId(categoria);
            sqlAuditService.registrar("SELECT",
                    "SELECT p.*\nFROM produto p\nJOIN produto_pertence_categoria pc ON pc.cod_produto = p.cod_produto\nJOIN categoria c ON c.cod_categoria = pc.cod_categoria\nWHERE c.nome = " + SqlAuditService.valorSql(cat.getNome()) + ";");
        } else {
            model.addAttribute("produtos", catalogoService.listarTodosProdutos());
            sqlAuditService.registrar("SELECT",
                    "SELECT *\nFROM produto;");
        }

        model.addAttribute("categorias", catalogoService.listarCategorias());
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
}