package br.com.lojaroupas.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import javax.sql.DataSource;

import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SqlAuditInspector implements StatementInspector {

    private static final String INSERT_LOG_SQL =
            "INSERT INTO log_queries (data_hora, usuario_email, tipo_operacao, rota_http, sql_executado) VALUES (?, ?, ?, ?, ?)";

    private final ObjectProvider<DataSource> dataSourceProvider;
    private final String targetEmail;

    public SqlAuditInspector(ObjectProvider<DataSource> dataSourceProvider,
                              @Value("${app.sql-log.email:teste.bd@lojaroupas.com}") String targetEmail) {
        this.dataSourceProvider = dataSourceProvider;
        this.targetEmail = targetEmail;
    }

    @Override
    public String inspect(String sql) {
        if (sql == null || sql.isBlank()) {
            return sql;
        }

        String sqlLower = sql.toLowerCase();
        if (sqlLower.contains("log_queries")) {
            return sql;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return sql;
        }

        if (!targetEmail.equalsIgnoreCase(auth.getName())) {
            return sql;
        }

        String tipoOperacao = extrairTipoOperacao(sqlLower.stripLeading());
        if (tipoOperacao == null) {
            return sql;
        }

        DataSource ds = dataSourceProvider.getIfAvailable();
        if (ds == null) {
            return sql;
        }

        String rota = obterRotaAtual();
        String email = auth.getName();

        try (Connection conn = ds.getConnection()) {
            if (!conn.getAutoCommit()) {
                conn.setAutoCommit(true);
            }
            if (conn.isReadOnly()) {
                conn.setReadOnly(false);
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT_LOG_SQL)) {
                ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(2, email);
                ps.setString(3, tipoOperacao);
                ps.setString(4, rota);
                ps.setString(5, sql);
                ps.executeUpdate();
            }
        } catch (Exception ignored) {
            // Não interrompe a operação principal caso ocorra falha no log
        }

        return sql;
    }

    private String extrairTipoOperacao(String sqlTrimmedLower) {
        if (sqlTrimmedLower.startsWith("select")) {
            return "SELECT";
        }
        if (sqlTrimmedLower.startsWith("insert")) {
            return "INSERT";
        }
        if (sqlTrimmedLower.startsWith("update")) {
            return "UPDATE";
        }
        if (sqlTrimmedLower.startsWith("delete")) {
            return "DELETE";
        }
        return null;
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
