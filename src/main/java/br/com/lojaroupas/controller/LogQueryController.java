package br.com.lojaroupas.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.lojaroupas.repository.LogQueryRepository;

@Controller
@RequestMapping("/logs-sql")
public class LogQueryController {

    private final LogQueryRepository logQueryRepository;
    private final String targetEmail;

    public LogQueryController(LogQueryRepository logQueryRepository,
                              @Value("${app.sql-log.email:teste.bd@lojaroupas.com}") String targetEmail) {
        this.logQueryRepository = logQueryRepository;
        this.targetEmail = targetEmail;
    }

    @GetMapping
    public String listarLogs(Authentication authentication, Model model) {
        if (!podeAcessar(authentication)) {
            return "redirect:/";
        }
        model.addAttribute("logs", logQueryRepository.findTop100ByOrderByIdDesc());
        model.addAttribute("emailMonitorado", targetEmail);
        return "logs-sql";
    }

    @PostMapping("/limpar")
    public String limparLogs(Authentication authentication,
                             @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "/logs-sql") String redirect,
                             RedirectAttributes redirectAttributes) {
        if (!podeAcessar(authentication)) {
            return "redirect:/";
        }
        logQueryRepository.deleteAll();
        redirectAttributes.addFlashAttribute("sucesso", "Logs SQL limpos com sucesso!");
        return "redirect:" + ("/admin".equals(redirect) ? "/admin" : "/logs-sql");
    }

    private boolean podeAcessar(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        boolean isTesteBd = targetEmail.equalsIgnoreCase(authentication.getName());
        boolean isFuncionario = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_FUNCIONARIO".equals(a.getAuthority()));
        return isTesteBd || isFuncionario;
    }
}
