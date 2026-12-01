package br.com.lojaroupas.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import br.com.lojaroupas.repository.PessoaRepository;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final PessoaRepository pessoaRepository;
    private final String targetEmail;

    public GlobalControllerAdvice(PessoaRepository pessoaRepository,
                                  @Value("${app.sql-log.email:teste.bd@lojaroupas.com}") String targetEmail) {
        this.pessoaRepository = pessoaRepository;
        this.targetEmail = targetEmail;
    }

    @ModelAttribute("primeiroNome")
    public String adicionarPrimeiroNome(Principal principal) {
        if (principal == null) {
            return null;
        }
        return pessoaRepository.findByEmail(principal.getName())
                .map(pessoa -> {
                    String nome = pessoa.getNomeCompleto().trim();
                    int espaco = nome.indexOf(' ');
                    return (espaco > 0) ? nome.substring(0, espaco) : nome;
                })
                .orElse(null);
    }

    @ModelAttribute("isFuncionario")
    public boolean adicionarIsFuncionario(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_FUNCIONARIO".equals(a.getAuthority()));
    }

    @ModelAttribute("isUsuarioTesteBd")
    public boolean adicionarIsUsuarioTesteBd(Principal principal) {
        return principal != null && targetEmail.equalsIgnoreCase(principal.getName());
    }
}