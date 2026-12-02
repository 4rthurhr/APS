# BadPlay — Plataforma Desktop de Streaming

Aplicação desktop com interface gráfica desenvolvida em **Java (POO + Java Swing)** para a disciplina de **Análise e Projeto de Sistemas (Avaliação 3 — IFPB)**.

> **Equipe:** Arthur Henrique, Gustavo Davi, Lauro Gabriel e Pedro Emanuel

---

## Sobre o Projeto

O **BadPlay** é um sistema de gerenciamento de plataforma de streaming de filmes e séries construído 100% em Java desktop (sem API REST ou servidor web), aplicando os conceitos de **Programação Orientada a Objetos** e **arquitetura em camadas**.

O sistema atende dois perfis de atores:

- **Usuário:** cadastra conta, assina planos, busca conteúdos no catálogo, assiste títulos (registrando histórico), avalia de 1 a 5 estrelas, organiza listas de desejo e consulta recomendações.
- **Administrador:** gerencia o catálogo completo (filmes, séries, temporadas, episódios e gêneros), planos de assinatura, recomendações para usuários e cadastro de outros administradores.

---

## Tecnologias e Conceitos Utilizados

- **Linguagem:** Java (JDK 17+ / testado em OpenJDK 23)
- **Interface Gráfica:** Java Swing (tema escuro customizado, sem dependências externas)
- **Persistência Local:** Serialização Java em arquivo local (`badplay_dados.dat`) com carga automática de dados iniciais de demonstração na primeira execução
- **Conceitos de POO aplicados:**
  - **Abstração e Herança:** classe abstrata `Conteudo` especializada por `Filme` e `Serie`
  - **Polimorfismo:** método abstrato `getResumoDetalhes()` sobrescrito em `Filme` e `Serie`
  - **Composição:** `Serie` → `Temporada` → `Episodio`
  - **Encapsulamento e Enums:** `TipoPlano`, `StatusAssinatura`, `TipoConteudo`
  - **Exceções Customizadas:** `ValidacaoException` e `RecursoNaoEncontradoException`

---

## Estrutura do Projeto

```text
aps/
├── executar.bat                     # Script Windows para compilar e executar automaticamente
├── README.md
└── src/
    └── com/badplay/
        ├── Main.java                # Ponto de entrada da aplicação
        ├── exception/
        │   ├── ValidacaoException.java
        │   └── RecursoNaoEncontradoException.java
        ├── model/                   # Entidades de domínio e enums
        │   ├── Administrador.java
        │   ├── Assinatura.java
        │   ├── Avaliacao.java
        │   ├── Conteudo.java        # Superclasse abstrata
        │   ├── DadosPagamento.java
        │   ├── Episodio.java
        │   ├── Filme.java           # Estende Conteudo
        │   ├── Genero.java
        │   ├── Historico.java
        │   ├── ListaDesejo.java
        │   ├── Plano.java
        │   ├── Recomendacao.java
        │   ├── Serie.java           # Estende Conteudo (composta por Temporadas)
        │   ├── StatusAssinatura.java
        │   ├── Temporada.java       # Composta por Episódios
        │   ├── TipoConteudo.java
        │   ├── TipoPlano.java
        │   └── Usuario.java
        ├── repository/
        │   └── BancoDeDados.java    # Persistência local (.dat) + dados iniciais (seed)
        ├── service/                 # Regras de negócio e validações (RF01–RF12)
        │   ├── CatalogoService.java
        │   ├── InteracaoService.java
        │   ├── PlanoAssinaturaService.java
        │   └── UsuarioService.java
        └── ui/                      # Interface gráfica Java Swing
            ├── DialogDetalheConteudo.java  # T04: Assistir, Avaliar, Adicionar à lista
            ├── TelaCadastroUsuario.java    # T01: Cadastro de usuário
            ├── TelaLogin.java              # Acesso Usuário / Administrador
            ├── TelaPrincipalAdmin.java     # Painel administrativo (CRUDs)
            ├── TelaPrincipalUsuario.java   # T02, T03, T05, Histórico e Recomendações
            └── TemaUI.java                 # Paleta de cores e componentes estilizados
```

---

## Requisitos Funcionais Atendidos

| ID | Requisito | Regras implementadas |
|----|-----------|----------------------|
| **RF01** | Cadastrar usuário | E-mail único; senha com mínimo de 6 caracteres; data de nascimento obrigatória. |
| **RF02** | Cadastrar administrador | E-mail único; senha com mínimo de 6 caracteres. |
| **RF03** | Gerenciar filmes | CRUD completo; vinculado a um administrador; duração positiva; URL obrigatória. |
| **RF04** | Gerenciar séries, temporadas e episódios | Composição em 3 níveis; números de temporada/episódio e duração positivos; URL obrigatória. |
| **RF05** | Gerenciar gêneros | Nome único (case-insensitive); associação N:N com conteúdos. |
| **RF06** | Buscar e consultar conteúdo | Busca por título com mínimo de 2 caracteres (case-insensitive, ordem alfabética) e consulta por ID. |
| **RF07** | Gerenciar planos | Tipos `BASICO`, `PADRAO` ou `PREMIUM`; valor positivo. |
| **RF08** | Assinar plano | Cancela assinatura `ATIVA` anterior; nova assinatura válida por 30 dias; validação de cartão (16 dígitos), titular e CVV (3–4 dígitos). |
| **RF09** | Registrar histórico | Registro único por usuário e conteúdo; assistir novamente atualiza data e hora. |
| **RF10** | Avaliar conteúdo | Nota de 1 a 5; nova avaliação do mesmo usuário substitui a anterior. |
| **RF11** | Gerenciar listas de desejo | Criar/excluir lista, adicionar/remover conteúdos sem duplicidade na mesma lista. |
| **RF12** | Recomendações | Liga um usuário a um conteúdo com motivo obrigatório. |

---

## Documentação

Os documentos de visão, casos de uso, classes, sequências e atividades estão na pasta [documentacao](documentacao/README.md), com os PDFs e os arquivos editáveis.

---

## Como Executar

### Opção 1 — Script rápido (Windows)
Dê um duplo clique em `executar.bat` na raiz do projeto. Ele localiza automaticamente o JDK instalado, compila os arquivos para `out/` e abre o BadPlay.

### Opção 2 — Via IDE (IntelliJ IDEA, Eclipse ou VS Code)
1. Abra a pasta do projeto na IDE.
2. Marque `src` como pasta de código-fonte (*Sources Root*).
3. Execute a classe `com.badplay.Main`.

### Opção 3 — Via terminal
```bash
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out com.badplay.Main
```

---

## Contas Prontas para Teste

Na primeira execução, o sistema cria automaticamente alguns conteúdos de exemplo e duas contas:

- **Usuário:** `usuario@badplay.com` / `123456`
- **Administrador:** `admin@badplay.com` / `123456`

*(Os dados ficam salvos em `badplay_dados.dat`. Caso queira resetar a base para o estado inicial, basta apagar esse arquivo.)*
