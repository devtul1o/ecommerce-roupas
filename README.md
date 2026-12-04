# Loja de Roupas — E-commerce em Java

<p align="center">
  <strong>Uma aplicação web de e-commerce de vestuário desenvolvida com Java e Spring Boot.</strong>
  <br>
  Catálogo, carrinho persistente, checkout integrado ao Mercado Pago e gerenciamento administrativo.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white" alt="Java 25">
  <img src="https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.2.0">
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL 16">
  <img src="https://img.shields.io/badge/Bootstrap-5-7952B3?logo=bootstrap&logoColor=white" alt="Bootstrap 5">
  <img src="https://img.shields.io/badge/Thymeleaf-Template-005F0F?logo=thymeleaf&logoColor=white" alt="Thymeleaf">
  <img src="https://img.shields.io/badge/Payment-Mercado%20Pago-00AEEF?logo=mercadopago&logoColor=white" alt="Mercado Pago">
</p>

---

## Sobre o projeto

Aplicação web de e-commerce de vestuário desenvolvida com **Java, Spring Boot, Spring Data JPA, Spring Security, PostgreSQL, Thymeleaf e Bootstrap 5**, integrada ao **Mercado Pago Checkout Pro** e à API **ViaCEP**.

O projeto utiliza arquitetura em camadas (**MVC + Service + Repository + DTOs**) e modelagem relacional. A aplicação contempla navegação pelo catálogo, carrinho, checkout, pagamentos em ambiente Sandbox e gerenciamento administrativo de produtos e entregas.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura e organização](#arquitetura-e-organização)
- [Modelagem de dados](#modelagem-de-dados)
- [Pré-requisitos](#pré-requisitos)
- [Configuração e execução](#configuração-e-execução)
- [Credenciais de teste](#credenciais-de-teste)
- [Testando o pagamento](#testando-o-pagamento)
- [Integrações externas](#integrações-externas)
- [Segurança e observações](#segurança-e-observações)

---

## Funcionalidades

### Área do cliente

- **Vitrine e catálogo (`/`):** listagem de produtos com imagens, preços e acesso às páginas de detalhes.
- **Detalhes do produto:** seleção de variações de tamanho e cor, com validação da disponibilidade em estoque.
- **Cadastro e autenticação (`/cadastro` e `/login`):** registro de clientes com senhas protegidas por `BCrypt`.
- **Carrinho de compras (`/carrinho`):** adição, atualização de quantidades e remoção de itens, com persistência no banco de dados.
- **Checkout (`/checkout`):** cadastro de endereços, preenchimento de endereço por CEP com ViaCEP, complemento e seleção do método de pagamento; parcelamento é configurado para cartão de crédito.
- **Pagamento com Mercado Pago (Sandbox):** redirecionamento para o Checkout Pro e configuração dos métodos de pagamento e parcelas de acordo com a opção escolhida.
- **Meus pedidos (`/meus-pedidos`):** histórico, acompanhamento dos status `AGUARDANDO_PAGAMENTO`, `APROVADA` e `NEGADA`, retomada de pagamento pendente, cancelamento de pedido pendente e informações de entrega/rastreio quando cadastradas.

### Área administrativa

A área administrativa (`/admin`) é restrita a usuários com perfil `ROLE_FUNCIONARIO`.

- Criação automática do usuário administrador durante a inicialização, por meio de `DataInitializer`.
- Cadastro, edição e exclusão de categorias e produtos. A marca é informada como um campo do produto; não há gerenciamento separado de entidades de marca.
- Gerenciamento de variações (tamanho e cor) e estoque.
- Gerenciamento logístico de pedidos, cadastro de código de rastreio e transportadora e atualização do status das entregas.
- Visualização dos registros de auditoria SQL no painel administrativo.

---

## Tecnologias

| Camada | Tecnologia | Finalidade |
|---|---|---|
| Linguagem | Java 25 | Desenvolvimento do backend |
| Framework | Spring Boot 4.2.0 | Estrutura e execução da aplicação |
| API Web | Spring Web MVC | Controladores e rotas HTTP |
| Persistência | Spring Data JPA | Acesso aos dados |
| ORM | Hibernate / Jakarta Persistence | Mapeamento objeto-relacional |
| Banco de dados | PostgreSQL 16 (Docker Compose) | Persistência relacional |
| Segurança | Spring Security | Autenticação e autorização |
| Criptografia de senhas | BCrypt | Armazenamento de senhas |
| Validação | Spring Boot Validation | Validação de dados |
| Templates | Thymeleaf | Renderização das páginas |
| Interface | HTML5, Bootstrap 5 e JavaScript | Construção da interface |
| Comunicação assíncrona | Fetch API | Requisições no frontend |
| Pagamentos | SDK Java do Mercado Pago | Integração com Checkout Pro |
| Consulta de endereço | ViaCEP | Busca de endereço por CEP |
| Build | Maven Wrapper | Build e execução do projeto |
| Contêineres | Docker e Docker Compose | Execução da aplicação e do banco |

---

## Arquitetura e organização

O sistema adota uma arquitetura em camadas, separando controladores MVC, regras de negócio, persistência e modelos de domínio.

### Estrutura de pacotes

Estrutura em `src/main/java/br/com/lojaroupas` (arquivos principais; `*Repository` representa as interfaces de repositório do pacote):

```text
br.com.lojaroupas
├── EcommerceRoupasApplication.java
├── config
│   ├── DataInitializer.java
│   ├── HibernateConfig.java
│   ├── SecurityConfig.java
│   └── SqlAuditInspector.java
├── controller
│   ├── AdminController.java
│   ├── CadastroController.java
│   ├── CarrinhoController.java
│   ├── CompraController.java
│   ├── GlobalControllerAdvice.java
│   ├── HomeController.java
│   └── LogQueryController.java
├── dto
│   ├── CadastroClienteDTO.java
│   └── CheckoutDTO.java
├── exception
│   └── RegraNegocioException.java
├── model
│   ├── Entidades JPA (Pessoa, Cliente, Funcionario, Produto, Compra, Pagamento etc.)
│   ├── enums
│   │   ├── MetodoPagamento.java
│   │   ├── StatusCompra.java
│   │   ├── StatusEntrega.java
│   │   ├── StatusPagamento.java
│   │   └── StatusParcela.java
│   └── id
│       ├── ItemCarrinhoId.java
│       ├── ItemCompraId.java
│       └── ParcelaId.java
├── repository
│   └── Interfaces Spring Data JPA (*Repository.java)
└── service
    ├── CarrinhoService.java
    ├── CatalogoService.java
    ├── ClienteService.java
    ├── CompraService.java
    ├── CustomUserDetailsService.java
    ├── EntregaService.java
    ├── MercadoPagoService.java
    └── SqlAuditService.java
```

### Responsabilidades das camadas

- **Config:** configurações de segurança, inicialização dos dados e auditoria SQL.
- **Controller:** recebe requisições HTTP, coordena o fluxo da aplicação e retorna páginas ou redirecionamentos.
- **DTO:** transporta dados entre as camadas, evitando a exposição direta das entidades em alguns fluxos.
- **Exception:** exceções relacionadas às regras de negócio.
- **Model:** entidades persistidas, enums e identificadores compostos.
- **Repository:** abstrai operações de consulta e persistência.
- **Service:** concentra regras de negócio e integrações operacionais.

---

## Modelagem de dados

A aplicação utiliza PostgreSQL como banco de dados relacional e Hibernate/JPA para o mapeamento objeto-relacional.

### Herança entre usuários

A entidade `Pessoa` funciona como classe-base para `Cliente` e `Funcionario`. Essa estrutura centraliza atributos e comportamentos comuns e permite autenticação unificada por meio do Spring Security.

A diferenciação dos perfis ocorre pelas autoridades:

- `ROLE_CLIENTE`
- `ROLE_FUNCIONARIO`

Essas autoridades controlam o acesso às funcionalidades e direcionam os usuários conforme seu perfil.

### Principais relacionamentos

| Relacionamento | Cardinalidade |
|---|---|
| Cliente — Carrinho | 1:1 |
| Carrinho — ItemCarrinho | 1:N |
| Compra — ItemCompra | 1:N |
| Compra — Entrega | 1:1 |
| Compra — Pagamento | 1:N |
| Pagamento — Parcela | 1:N |

Os status de compra usados pela aplicação são `AGUARDANDO_PAGAMENTO`, `APROVADA` e `NEGADA`.

---

## Pré-requisitos

Para a execução com Docker Compose:

- **Docker** com Docker Compose disponível.
- **Git** para clonar o repositório.
- Uma conta de desenvolvedor do Mercado Pago e um **Access Token de teste (Sandbox)** para testar pagamentos.

Para executar a aplicação diretamente com Maven Wrapper, instale também o **Java JDK 25**. O Compose usa PostgreSQL 16 e não exige uma instalação local de PostgreSQL.

---

## Configuração e execução

### 1. Clone o repositório

```bash
git clone https://github.com/devtul1o/ecommerce-roupas.git
cd ecommerce-roupas
```

### 2. Configure as variáveis de ambiente

Copie `.env.example` para `.env` na raiz do projeto, no mesmo diretório do `pom.xml`, e preencha as credenciais. O arquivo `.env` é ignorado pelo Git; não o versione nem compartilhe tokens reais.

**Windows (PowerShell):**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS:**

```bash
cp .env.example .env
```

No `.env`, `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD` configuram o container do banco; `DB_URL`, `DB_USER` e `DB_PASSWORD` são usados quando a aplicação roda fora do Compose. Mantenha usuário e senha coerentes entre as variáveis do banco e da aplicação. Para pagamentos, substitua `MP_ACCESS_TOKEN` por um Access Token de teste do Mercado Pago. O projeto usa `APP_BASE_URL=http://localhost:8080` no ambiente local.

### 3. Execute com Docker Compose (aplicação e banco)

Com Docker em execução e o `.env` configurado:

```bash
docker compose up --build
```

A aplicação ficará disponível em `http://localhost:8080`. O PostgreSQL do Compose fica acessível pela porta `5433` no host. Para encerrar os serviços, use `Ctrl+C`; para removê-los, execute `docker compose down`. Os dados do banco permanecem no volume nomeado do Compose, a menos que esse volume seja removido explicitamente.

> Se o objetivo for apenas navegar pelo sistema, a aplicação pode iniciar com o token de demonstração de fallback do Compose; a criação de pagamentos no Mercado Pago requer um Access Token válido de teste.

### Alternativa: rodar a aplicação com Maven Wrapper

Com `.env` preenchido, execute primeiro somente o banco do Compose:

```bash
docker compose up -d postgres
```

Depois, em outro terminal, inicie a aplicação:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

Essa alternativa requer Java JDK 25 instalado. A configuração `DB_URL` do `.env.example` aponta para o banco publicado em `localhost:5433`.

---

## Credenciais de teste

`DataInitializer` cria os usuários abaixo quando eles ainda não existem no banco. Ele também inicializa categorias, produtos, variações e estoques de demonstração. Se os usuários já existirem, a senha gravada no banco não é redefinida automaticamente pela inicialização.

### Administrador (`ROLE_FUNCIONARIO`)

| Campo | Valor |
|---|---|
| E-mail | `admin@lojaroupas.com` |
| Senha inicial | `admin123` |
| Painel administrativo | `http://localhost:8080/admin` |

A conta tem acesso administrativo a categorias, produtos, variações/estoque, entregas e registros de auditoria SQL.

### Cliente de teste com auditoria SQL (`ROLE_CLIENTE`)

| Campo | Valor |
|---|---|
| E-mail | `teste.bd@lojaroupas.com` |
| Senha inicial | `teste123` |
| Tela de Logs SQL | `http://localhost:8080/logs-sql` |

A conta pode usar as funções de cliente, como catálogo, filtros, carrinho, checkout e pedidos. O `SqlAuditInspector` registra consultas `SELECT`, `INSERT`, `UPDATE` e `DELETE` executadas enquanto esse usuário está autenticado, exceto as próprias operações de gravação do log. A página `/logs-sql` também pode ser acessada por usuários `ROLE_FUNCIONARIO`; outros usuários autenticados não têm permissão para visualizar ou limpar os registros.

> **Atenção:** essas são credenciais públicas de demonstração, criadas com senhas conhecidas e destinadas somente a desenvolvimento/avaliação local. Não use esses usuários nem essas senhas em produção. Para testar, use uma base local descartável e não exponha o serviço publicamente com essas credenciais.

---

## Testando o pagamento

### Mercado Pago Checkout Pro — Sandbox

1. Inicie a aplicação e entre com uma conta cliente (pode usar a conta de teste acima).
2. Navegue pelo catálogo, adicione um produto ao carrinho e acesse `/checkout`.
3. Cadastre um endereço; o formulário consulta a API ViaCEP pelo CEP informado.
4. Selecione **Cartão de Crédito**, escolha o número de parcelas e confirme o pedido.
5. O sistema redirecionará para o Mercado Pago Checkout Pro em ambiente Sandbox. Use um cartão de teste disponibilizado na documentação oficial do Mercado Pago e, para simular aprovação, informe `APRO` como nome do titular, conforme as instruções de teste do Mercado Pago.
6. Ao retornar pelo fluxo de sucesso do Checkout Pro, a aplicação chama a rotina que aprova o pagamento e redireciona para `/meus-pedidos`. Esse fluxo de demonstração usa a URL de retorno; não deve ser interpretado como confirmação de pagamento adequada para produção.
7. Para testar a entrega, entre como administrador, cadastre o código de rastreio e a transportadora e atualize o status. Depois volte à conta cliente e consulte `/meus-pedidos`.

Documentação oficial: [Mercado Pago — Cartões de teste](https://www.mercadopago.com.br/developers/pt/docs/checkout-pro/additional-content/test-cards).

---

## Integrações externas

### Mercado Pago Checkout Pro

A integração utiliza o SDK oficial do Mercado Pago para Java, cria uma preferência de pagamento e redireciona o cliente ao Checkout Pro. O retorno do fluxo direciona para as rotas de sucesso, falha ou pendência da aplicação. Os testes devem ser feitos em Sandbox.

### ViaCEP

A API ViaCEP consulta informações de endereço a partir do CEP informado pelo cliente para preencher os campos correspondentes durante o checkout.

Documentação: [ViaCEP](https://viacep.com.br/).

---

## Segurança e observações

- As senhas dos usuários são armazenadas com `BCrypt`.
- O acesso à área administrativa é restrito ao perfil `ROLE_FUNCIONARIO`.
- O token do Mercado Pago é fornecido por variável de ambiente; não publique tokens reais.
- O arquivo `.env` não deve ser enviado ao controle de versão. Use `.env.example` como modelo sem segredos.
- As contas de demonstração têm senhas conhecidas e não são adequadas para produção.
- O ambiente Sandbox e cartões de teste são exclusivos para testes. O fluxo de retorno descrito acima é demonstrativo e não substitui mecanismos de confirmação de pagamento apropriados para um sistema de produção.

---

<p align="center">
  Desenvolvido como projeto final para a disciplina Programação Orientada a Objetos por Túlio Santos de Souza Silva e Pedro Henrique Pereira Ramos.
</p>
