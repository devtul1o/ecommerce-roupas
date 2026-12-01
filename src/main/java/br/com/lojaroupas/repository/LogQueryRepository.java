package br.com.lojaroupas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.lojaroupas.model.LogQuery;

public interface LogQueryRepository extends JpaRepository<LogQuery, Long> {
    List<LogQuery> findTop100ByOrderByIdDesc();
}
