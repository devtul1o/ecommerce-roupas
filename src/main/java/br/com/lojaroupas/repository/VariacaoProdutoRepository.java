package br.com.lojaroupas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.lojaroupas.model.VariacaoProduto;

public interface VariacaoProdutoRepository extends JpaRepository<VariacaoProduto, Long> {
    List<VariacaoProduto> findByProdutoCodProduto(Long codProduto);

    @Query("SELECT DISTINCT v.tamanho FROM VariacaoProduto v ORDER BY v.tamanho ASC")
    List<String> listarTamanhosDistintos();

    @Query("SELECT DISTINCT v.cor FROM VariacaoProduto v ORDER BY v.cor ASC")
    List<String> listarCoresDistintas();
}
