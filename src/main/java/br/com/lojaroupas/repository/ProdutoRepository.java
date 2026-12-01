package br.com.lojaroupas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import br.com.lojaroupas.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {
    List<Produto> findByNomeContainingIgnoreCase(String nome);
    List<Produto> findByCategoriasCodCategoria(Long codCategoria);

    @Query("SELECT DISTINCT p.marca FROM Produto p ORDER BY p.marca ASC")
    List<String> listarMarcasDistintas();
}
