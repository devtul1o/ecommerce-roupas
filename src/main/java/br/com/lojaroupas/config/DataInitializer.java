package br.com.lojaroupas.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.lojaroupas.model.Carrinho;
import br.com.lojaroupas.model.Cliente;
import br.com.lojaroupas.model.Funcionario;
import br.com.lojaroupas.repository.CarrinhoRepository;
import br.com.lojaroupas.repository.ClienteRepository;
import br.com.lojaroupas.repository.FuncionarioRepository;
import br.com.lojaroupas.repository.PessoaRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner criarAdminPadrao(PessoaRepository pessoaRepository,
                                       FuncionarioRepository funcionarioRepository,
                                       ClienteRepository clienteRepository,
                                       CarrinhoRepository carrinhoRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            String emailAdmin = "admin@lojaroupas.com";
            if (!pessoaRepository.existsByEmail(emailAdmin)) {
                Funcionario admin = new Funcionario();
                admin.setCpf("000.000.000-00");
                admin.setNomeCompleto("Administrador Loja");
                admin.setEmail(emailAdmin);
                admin.setSenha(passwordEncoder.encode("admin123"));
                admin.setDataNascimento(LocalDate.of(1990, 1, 1));
                admin.setMatricula("FUNC-001");
                admin.setCargo("Gerente");
                admin.setDataAdmissao(LocalDate.now());
                funcionarioRepository.save(admin);
            }

            String emailTesteBd = "teste.bd@lojaroupas.com";
            if (!pessoaRepository.existsByEmail(emailTesteBd)) {
                Cliente clienteTeste = new Cliente();
                clienteTeste.setCpf("111.111.111-11");
                clienteTeste.setNomeCompleto("Usuário Teste BD");
                clienteTeste.setEmail(emailTesteBd);
                clienteTeste.setSenha(passwordEncoder.encode("teste123"));
                clienteTeste.setDataNascimento(LocalDate.of(2000, 1, 1));
                Cliente salvo = clienteRepository.save(clienteTeste);

                Carrinho carrinho = new Carrinho();
                carrinho.setCliente(salvo);
                carrinhoRepository.save(carrinho);
            }
        };
    }
}