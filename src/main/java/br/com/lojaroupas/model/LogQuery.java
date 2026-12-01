package br.com.lojaroupas.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "log_queries")
public class LogQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "usuario_email", nullable = false, length = 150)
    private String usuarioEmail;

    @Column(name = "tipo_operacao", nullable = false, length = 20)
    private String tipoOperacao;

    @Column(name = "rota_http", length = 255)
    private String rotaHttp;

    @Column(name = "sql_executado", nullable = false, columnDefinition = "TEXT")
    private String sqlExecutado;

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public String getTipoOperacao() {
        return tipoOperacao;
    }

    public String getRotaHttp() {
        return rotaHttp;
    }

    public String getSqlExecutado() {
        return sqlExecutado;
    }
}
