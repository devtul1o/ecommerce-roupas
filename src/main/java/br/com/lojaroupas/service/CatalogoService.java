package br.com.lojaroupas.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public CatalogoService(ProdutoRepository produtoRepository,
                           CategoriaRepository categoriaRepository,
                           VariacaoProdutoRepository variacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.variacaoRepository = variacaoRepository;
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

    public Produto buscarProdutoPorId(Long codProduto) {
        return produtoRepository.findById(codProduto)
                .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public Categoria salvarCategoria(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Produto salvarProduto(Produto produto) {
        return produtoRepository.save(produto);
    }

    @Transactional
    public VariacaoProduto adicionarVariacao(Long codProduto, VariacaoProduto variacao) {
        Produto produto = buscarProdutoPorId(codProduto);
        variacao.setProduto(produto);
        return variacaoRepository.save(variacao);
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
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluirCategoria(Long codCategoria) {
        Categoria categoria = buscarCategoriaPorId(codCategoria);
        if (!produtoRepository.findByCategoriasCodCategoria(codCategoria).isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir uma categoria que possui produtos vinculados.");
        }
        categoriaRepository.delete(categoria);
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
        return produtoRepository.save(produto);
    }

    @Transactional
    public void excluirProduto(Long codProduto) {
        Produto produto = buscarProdutoPorId(codProduto);
        variacaoRepository.deleteAll(produto.getVariacoes());
        produtoRepository.delete(produto);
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
        return variacaoRepository.save(variacao);
    }

    @Transactional
    public void excluirVariacao(Long codVariacao) {
        VariacaoProduto variacao = variacaoRepository.findById(codVariacao)
                .orElseThrow(() -> new RegraNegocioException("Variação não encontrada."));
        variacaoRepository.delete(variacao);
    }
}