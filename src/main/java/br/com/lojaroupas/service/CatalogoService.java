package br.com.lojaroupas.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;

import br.com.lojaroupas.exception.RegraNegocioException;
import br.com.lojaroupas.model.Categoria;
import br.com.lojaroupas.model.Produto;
import br.com.lojaroupas.model.VariacaoProduto;
import br.com.lojaroupas.repository.CategoriaRepository;
import br.com.lojaroupas.repository.ProdutoRepository;
import br.com.lojaroupas.repository.VariacaoProdutoRepository;

@Service
public class CatalogoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final VariacaoProdutoRepository variacaoRepository;
    private final SqlAuditService sqlAuditService;

    public CatalogoService(ProdutoRepository produtoRepository,
                           CategoriaRepository categoriaRepository,
                           VariacaoProdutoRepository variacaoRepository,
                           SqlAuditService sqlAuditService) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.variacaoRepository = variacaoRepository;
        this.sqlAuditService = sqlAuditService;
    }

    public List<Produto> listarTodosProdutos() {
        return produtoRepository.findAll();
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<Produto> listarPorCategoria(Long codCategoria) {
        return produtoRepository.findByCategoriasCodCategoria(codCategoria);
    }

    public List<Produto> filtrarProdutos(String busca,
                                         Long codCategoria,
                                         String tamanho,
                                         String cor,
                                         String marca,
                                         BigDecimal precoMin,
                                         BigDecimal precoMax,
                                         String ordenar) {
        Specification<Produto> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (busca != null && !busca.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nome")), "%" + busca.trim().toLowerCase() + "%"));
            }
            if (codCategoria != null) {
                Join<Object, Object> catJoin = root.join("categorias");
                predicates.add(cb.equal(catJoin.get("codCategoria"), codCategoria));
                query.distinct(true);
            }
            if ((tamanho != null && !tamanho.isBlank()) || (cor != null && !cor.isBlank())) {
                Join<Object, Object> varJoin = root.join("variacoes");
                if (tamanho != null && !tamanho.isBlank()) {
                    predicates.add(cb.equal(cb.lower(varJoin.get("tamanho")), tamanho.trim().toLowerCase()));
                }
                if (cor != null && !cor.isBlank()) {
                    predicates.add(cb.equal(cb.lower(varJoin.get("cor")), cor.trim().toLowerCase()));
                }
                query.distinct(true);
            }
            if (marca != null && !marca.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("marca")), marca.trim().toLowerCase()));
            }
            if (precoMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("preco"), precoMin));
            }
            if (precoMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("preco"), precoMax));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = switch (ordenar != null ? ordenar : "") {
            case "preco_asc" -> Sort.by(Sort.Direction.ASC, "preco");
            case "preco_desc" -> Sort.by(Sort.Direction.DESC, "preco");
            case "nome_asc" -> Sort.by(Sort.Direction.ASC, "nome");
            default -> Sort.by(Sort.Direction.ASC, "codProduto");
        };

        return produtoRepository.findAll(spec, sort);
    }

    public List<String> listarTamanhosDisponiveis() {
        return variacaoRepository.listarTamanhosDistintos();
    }

    public List<String> listarCoresDisponiveis() {
        return variacaoRepository.listarCoresDistintas();
    }

    public List<String> listarMarcasDisponiveis() {
        return produtoRepository.listarMarcasDistintas();
    }

    public Produto buscarProdutoPorId(Long codProduto) {
        return produtoRepository.findById(codProduto)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public Categoria salvarCategoria(Categoria categoria) {
        Categoria salva = categoriaRepository.save(categoria);
        sqlAuditService.registrar("INSERT",
                "INSERT INTO categoria (nome, descricao)\nVALUES ("
                        + SqlAuditService.valorSql(salva.getNome()) + ", "
                        + SqlAuditService.valorSql(salva.getDescricao()) + ");");
        return salva;
    }

    @Transactional
    public Produto salvarProduto(Produto produto) {
        Produto salvo = produtoRepository.save(produto);
        sqlAuditService.registrar("INSERT",
                "INSERT INTO produto (nome, descricao, marca, imagem, preco)\nVALUES ("
                        + SqlAuditService.valorSql(salvo.getNome()) + ", "
                        + SqlAuditService.valorSql(salvo.getDescricao()) + ", "
                        + SqlAuditService.valorSql(salvo.getMarca()) + ", "
                        + SqlAuditService.valorSql(salvo.getImagem()) + ", "
                        + salvo.getPreco() + ");");
        return salvo;
    }

    @Transactional
    public VariacaoProduto adicionarVariacao(Long codProduto, VariacaoProduto variacao) {
        Produto produto = buscarProdutoPorId(codProduto);
        variacao.setProduto(produto);
        VariacaoProduto salva = variacaoRepository.save(variacao);
        sqlAuditService.registrar("INSERT",
                "INSERT INTO variacao_produto (cod_produto, tamanho, cor, estoque)\nVALUES ("
                        + codProduto + ", "
                        + SqlAuditService.valorSql(salva.getTamanho()) + ", "
                        + SqlAuditService.valorSql(salva.getCor()) + ", "
                        + salva.getEstoque() + ");");
        return salva;
    }

    public Categoria buscarCategoriaPorId(Long codCategoria) {
        return categoriaRepository.findById(codCategoria)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));
    }

    @Transactional
    public Categoria atualizarCategoria(Long codCategoria, String nome, String descricao) {
        Categoria categoria = buscarCategoriaPorId(codCategoria);
        categoria.setNome(nome);
        categoria.setDescricao(descricao);
        Categoria salva = categoriaRepository.save(categoria);
        sqlAuditService.registrar("UPDATE",
                "UPDATE categoria\nSET nome = " + SqlAuditService.valorSql(salva.getNome())
                        + ", descricao = " + SqlAuditService.valorSql(salva.getDescricao())
                        + "\nWHERE cod_categoria = " + codCategoria + ";");
        return salva;
    }

    @Transactional
    public void excluirCategoria(Long codCategoria) {
        Categoria categoria = buscarCategoriaPorId(codCategoria);
        if (!produtoRepository.findByCategoriasCodCategoria(codCategoria).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir uma categoria que possui produtos vinculados.");
        }
        categoriaRepository.delete(categoria);
        sqlAuditService.registrar("DELETE",
                "DELETE FROM categoria\nWHERE cod_categoria = " + codCategoria + ";");
    }

    @Transactional
    public Produto atualizarProduto(Long codProduto, String nome, String descricao, String marca,
                                    String imagem, BigDecimal preco, Long codCategoria) {
        Produto produto = buscarProdutoPorId(codProduto);
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setMarca(marca);
        produto.setImagem(imagem);
        produto.setPreco(preco);
        produto.getCategorias().clear();
        if (codCategoria != null) {
            produto.getCategorias().add(buscarCategoriaPorId(codCategoria));
        }
        Produto salvo = produtoRepository.save(produto);
        sqlAuditService.registrar("UPDATE",
                "UPDATE produto\nSET nome = " + SqlAuditService.valorSql(salvo.getNome())
                        + ", descricao = " + SqlAuditService.valorSql(salvo.getDescricao())
                        + ", marca = " + SqlAuditService.valorSql(salvo.getMarca())
                        + ", preco = " + salvo.getPreco()
                        + "\nWHERE cod_produto = " + codProduto + ";");
        return salvo;
    }

    @Transactional
    public void excluirProduto(Long codProduto) {
        Produto produto = buscarProdutoPorId(codProduto);
        variacaoRepository.deleteAll(produto.getVariacoes());
        produtoRepository.delete(produto);
        sqlAuditService.registrar("DELETE",
                "DELETE FROM produto\nWHERE cod_produto = " + codProduto + ";");
    }

    public List<VariacaoProduto> listarTodasVariacoes() {
        return variacaoRepository.findAll();
    }

    @Transactional
    public VariacaoProduto atualizarVariacao(Long codVariacao, String tamanho, String cor, Integer estoque) {
        VariacaoProduto variacao = variacaoRepository.findById(codVariacao)
                .orElseThrow(() -> new RegraNegocioException("Variação não encontrada."));
        variacao.setTamanho(tamanho);
        variacao.setCor(cor);
        variacao.setEstoque(estoque);
        VariacaoProduto salva = variacaoRepository.save(variacao);
        sqlAuditService.registrar("UPDATE",
                "UPDATE variacao_produto\nSET tamanho = " + SqlAuditService.valorSql(salva.getTamanho())
                        + ", cor = " + SqlAuditService.valorSql(salva.getCor())
                        + ", estoque = " + salva.getEstoque()
                        + "\nWHERE variacao_produto = " + codVariacao + ";");
        return salva;
    }

    @Transactional
    public void excluirVariacao(Long codVariacao) {
        VariacaoProduto variacao = variacaoRepository.findById(codVariacao)
                .orElseThrow(() -> new RegraNegocioException("Variação não encontrada."));
        variacaoRepository.delete(variacao);
        sqlAuditService.registrar("DELETE",
                "DELETE FROM variacao_produto\nWHERE variacao_produto = " + codVariacao + ";");
    }
}