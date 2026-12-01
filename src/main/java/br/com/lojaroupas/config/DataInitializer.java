package br.com.lojaroupas.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.lojaroupas.model.Carrinho;
import br.com.lojaroupas.model.Categoria;
import br.com.lojaroupas.model.Cliente;
import br.com.lojaroupas.model.Funcionario;
import br.com.lojaroupas.model.Produto;
import br.com.lojaroupas.model.VariacaoProduto;
import br.com.lojaroupas.repository.CarrinhoRepository;
import br.com.lojaroupas.repository.CategoriaRepository;
import br.com.lojaroupas.repository.ClienteRepository;
import br.com.lojaroupas.repository.FuncionarioRepository;
import br.com.lojaroupas.repository.PessoaRepository;
import br.com.lojaroupas.repository.ProdutoRepository;
import br.com.lojaroupas.repository.VariacaoProdutoRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner criarAdminPadrao(PessoaRepository pessoaRepository,
                                       FuncionarioRepository funcionarioRepository,
                                       ClienteRepository clienteRepository,
                                       CarrinhoRepository carrinhoRepository,
                                       CategoriaRepository categoriaRepository,
                                       ProdutoRepository produtoRepository,
                                       VariacaoProdutoRepository variacaoRepository,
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

            Categoria catCamisetas = garantirCategoria(categoriaRepository, "Camisetas", "Camisetas casuais e esportivas");
            Categoria catCalcas = garantirCategoria(categoriaRepository, "Calças", "Calças jeans, sarja e moletom");
            Categoria catJaquetas = garantirCategoria(categoriaRepository, "Jaquetas", "Jaquetas e casacos para meia-estação e frio");
            Categoria catVestidos = garantirCategoria(categoriaRepository, "Vestidos", "Vestidos casuais e sociais");

            garantirProduto(produtoRepository, variacaoRepository,
                    "Camiseta Básica Algodão", "Malha macia 100% algodão para o dia a dia", "Hering",
                    "/images/foto1.avif", new BigDecimal("59.90"), catCamisetas,
                    List.of(
                            criarVariacao("P", "Branco", 15),
                            criarVariacao("M", "Preto", 12),
                            criarVariacao("G", "Azul", 8)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Camiseta Oversized Street", "Modelagem ampla com tecido encorpado", "Nike",
                    "/images/foto1.avif", new BigDecimal("129.90"), catCamisetas,
                    List.of(
                            criarVariacao("M", "Preto", 10),
                            criarVariacao("G", "Preto", 6),
                            criarVariacao("GG", "Branco", 4)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Calça Jeans Slim", "Corte moderno com elastano confortável", "Levi's",
                    "/images/foto1.avif", new BigDecimal("219.90"), catCalcas,
                    List.of(
                            criarVariacao("38", "Azul", 7),
                            criarVariacao("40", "Azul", 10),
                            criarVariacao("42", "Preto", 5)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Calça Jogger Moletom", "Ideal para treino ou uso casual", "Nike",
                    "/images/foto1.avif", new BigDecimal("169.90"), catCalcas,
                    List.of(
                            criarVariacao("P", "Preto", 9),
                            criarVariacao("M", "Cinza", 11),
                            criarVariacao("G", "Preto", 6)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Calça Sarja Chino", "Acabamento alinhado para trabalho e lazer", "Zara",
                    "/images/foto1.avif", new BigDecimal("189.90"), catCalcas,
                    List.of(
                            criarVariacao("38", "Bege", 8),
                            criarVariacao("40", "Bege", 10),
                            criarVariacao("42", "Verde", 4)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Jaqueta Corta-Vento", "Leve, resistente à água e respirável", "Adidas",
                    "/images/foto1.avif", new BigDecimal("259.90"), catJaquetas,
                    List.of(
                            criarVariacao("M", "Preto", 5),
                            criarVariacao("G", "Azul", 7),
                            criarVariacao("GG", "Preto", 3)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Jaqueta Jeans Clássica", "Jeans tradicional com botões metálicos", "Levi's",
                    "/images/foto1.avif", new BigDecimal("289.90"), catJaquetas,
                    List.of(
                            criarVariacao("P", "Azul", 4),
                            criarVariacao("M", "Azul", 6),
                            criarVariacao("G", "Preto", 2)
                    ));

            garantirProduto(produtoRepository, variacaoRepository,
                    "Vestido Midi Canelado", "Caimento ajustado com fenda lateral discreta", "Zara",
                    "/images/foto1.avif", new BigDecimal("149.90"), catVestidos,
                    List.of(
                            criarVariacao("P", "Verde", 8),
                            criarVariacao("M", "Preto", 10),
                            criarVariacao("G", "Bege", 5)
                    ));
        };
    }

    private Categoria garantirCategoria(CategoriaRepository repo, String nome, String descricao) {
        return repo.findByNomeIgnoreCase(nome).orElseGet(() -> {
            Categoria c = new Categoria();
            c.setNome(nome);
            c.setDescricao(descricao);
            return repo.save(c);
        });
    }

    private void garantirProduto(ProdutoRepository produtoRepo,
                                 VariacaoProdutoRepository variacaoRepo,
                                 String nome, String descricao, String marca,
                                 String imagem, BigDecimal preco, Categoria categoria,
                                 List<VariacaoProduto> variacoes) {
        if (!produtoRepo.findByNomeContainingIgnoreCase(nome).isEmpty()) {
            return;
        }
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setMarca(marca);
        produto.setImagem(imagem);
        produto.setPreco(preco);
        produto.getCategorias().add(categoria);
        Produto salvo = produtoRepo.save(produto);

        for (VariacaoProduto v : variacoes) {
            v.setProduto(salvo);
            variacaoRepo.save(v);
        }
    }

    private VariacaoProduto criarVariacao(String tamanho, String cor, int estoque) {
        VariacaoProduto v = new VariacaoProduto();
        v.setTamanho(tamanho);
        v.setCor(cor);
        v.setEstoque(estoque);
        return v;
    }
}