package br.com.lojaroupas.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class SqlAuditService {

    private static final String INSERT_LOG_SQL =
            "INSERT INTO log_queries (data_hora, usuario_email, tipo_operacao, rota_http, sql_executado) VALUES (?, ?, ?, ?, ?)";

    private final DataSource dataSource;
    private final String targetEmail;

    public SqlAuditService(DataSource dataSource,
                           @Value("${app.sql-log.email:teste.bd@lojaroupas.com}") String targetEmail) {
        this.dataSource = dataSource;
        this.targetEmail = targetEmail;
    }

    public void registrar(String tipoOperacao, String sqlFormatado) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return;
        }

        boolean isUsuarioTeste = targetEmail.equalsIgnoreCase(auth.getName());
        boolean isFuncionario = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_FUNCIONARIO".equals(a.getAuthority()));

        if (!isUsuarioTeste && !isFuncionario) {
            return;
        }

        try (Connection conn = dataSource.getConnection()) {
            if (!conn.getAutoCommit()) {
                conn.setAutoCommit(true);
            }
            if (conn.isReadOnly()) {
                conn.setReadOnly(false);
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT_LOG_SQL)) {
                ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(2, auth.getName());
                ps.setString(3, tipoOperacao);
                ps.setString(4, obterRotaAtual());
                ps.setString(5, sqlFormatado);
                ps.executeUpdate();
            }
        } catch (Exception ignored) {
            // Não interrompe a operação principal caso ocorra falha no log
        }
    }

    public static String valorSql(String valor) {
        if (valor == null) {
            return "NULL";
        }
        return "'" + valor.replace("'", "''") + "'";
    }

    private String obterRotaAtual() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            String query = request.getQueryString();
            String uri = request.getMethod() + " " + request.getRequestURI();
            return (query != null && !query.isBlank()) ? uri + "?" + query : uri;
        }
        return "SISTEMA";
    }
}
