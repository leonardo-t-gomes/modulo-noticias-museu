# Módulo de Notícias – Museu Treze de Maio

Aplicação desktop em Java 21 e JavaFX 21 com persistência em MySQL via JDBC para gerenciar e visualizar notícias do Museu Treze de Maio.

## Tecnologias e Requisitos

- **JDK:** Java 21
- **JavaFX:** 21
- **Banco de Dados:** MySQL Server e MySQL Connector/J
- **Build e IDEs:** Maven (IntelliJ IDEA, NetBeans ou terminal)

---

## 1. Preparação do Banco de Dados

O banco de dados roda localmente no MySQL e o script de criação e carga inicial está em `banco_de_dados/database.sql`.

1. Certifique-se de que o serviço do MySQL está em execução na máquina.
2. Execute o arquivo `banco_de_dados/database.sql` no cliente MySQL (MySQL Workbench, DBeaver ou terminal) para:
  - Criar o schema `museu_treze_de_maio`.
  - Criar as tabelas `USUARIO` e `NOTICIA` (com `perfil_acesso`, `categoria` e `situacao` numéricos, `imagem_capa VARCHAR(255) NULL` e chave estrangeira de `NOTICIA.id_usuario` para `USUARIO.id_usuario`).
  - Inserir os usuários e notícias iniciais de teste.
3. Exemplo via terminal:

mysql -u root -p < banco_de_dados/database.sql

- **Banco já existente:** como o script usa `CREATE TABLE IF NOT EXISTS`, alterações de estrutura não são aplicadas automaticamente em tabelas já criadas. Se necessário, recrie o banco/tabelas do zero antes de executar `banco_de_dados/database.sql`.
- **Integridade referencial:** `NOTICIA.id_usuario` referencia `USUARIO.id_usuario` (`ON DELETE RESTRICT`). Garanta que o `id_usuario` usado ao criar ou editar notícia exista na tabela `USUARIO`.
- **Configuração da conexão:** copie `config.example.properties` para `config.properties` na raiz do projeto (arquivo ignorado pelo `.gitignore`) e informe URL, usuário e senha do seu MySQL local:

db.url=jdbc:mysql://localhost:3306/museu_treze_de_maio?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.user=root
db.password=sua_senha_aqui

---

## 2. Compilação e Execução

### Pela IDE (IntelliJ IDEA / NetBeans)

1. Abra a pasta do projeto e aguarde a sincronização das dependências do Maven (JavaFX 21 e MySQL Connector/J).
2. Execute **Build / Rebuild** para compilar as classes e copiar os arquivos `.fxml` e recursos para `target/classes`.
3. Configure a execução da aplicação JavaFX com a classe principal (`HelloApplication`) e os argumentos do JavaFX 21 (`--module-path` e `--add-modules`), caso a IDE exija na execução direta.
4. Execute a aplicação para abrir o feed de notícias e testar as operações com o banco MySQL local.

### Pelo Terminal (Maven)

Na raiz do projeto, execute:

mvn clean compile
mvn javafx:run

Caso o `javafx-maven-plugin` não esteja configurado no `pom.xml`, rode `mvn clean compile` e inicie a classe principal pela sua IDE ou informando `--module-path` e `--add-modules` correspondentes ao JavaFX 21.

---

## 3. Fluxo e Funcionalidades do Módulo de Notícias

- **Feed (`FeedView.fxml` / `FeedController.java`):** exibe as notícias publicadas (`situacao = 2`) ordenadas por data de publicação e ID, permite buscar notícias por título e filtrar por categoria (`ComboBox<CategoriaEnum>`) e mostra no painel de detalhes título, metadados (categoria, data de publicação e situação), resumo, texto completo e imagem de capa (quando o arquivo existir em `uploads/noticias/`). Também gerencia o estado da sessão e exibe atalhos conforme o perfil autenticado (`Gerenciar Notícias`, `Usuários` para administrador e `Meu Perfil`).
- **Criar e editar notícias (`FormNoticiaView.fxml` / `FormNoticiaController.java`):** disponível para perfis `ADMINISTRADOR` e `EDITOR`; permite cadastrar novas notícias ou selecionar registros existentes na tabela de gestão (incluindo rascunhos, publicadas e arquivadas via `NoticiaDAO.getTodasNoticias()`), editar campos e alterar a situação (por exemplo, promover um rascunho para publicada), escolher imagem de capa opcional (copiada para `uploads/noticias/`) e persistir via `NoticiaDAO.inserir(...)` ou `NoticiaDAO.atualizar(...)`.
- **Excluir notícia (`FormNoticiaView.fxml` / `FormNoticiaController.java`):** na tabela de notícias da tela de gestão, permite selecionar uma notícia e acionar a exclusão (para perfis `ADMINISTRADOR` e `EDITOR`), solicitando confirmação antes de remover o registro no banco via `NoticiaDAO.excluir(...)` e atualizando a tabela e o formulário.

---

## 4. Estrutura Principal do Projeto

| Caminho | Descrição |
| :--- | :--- |
| `banco_de_dados/database.sql` | Script SQL de criação do banco, tabelas e carga inicial. |
| `config.example.properties` | Modelo de configuração de conexão com o banco (copiar para `config.properties`). |
| `src/main/java/database/Conexao.java` | Conexão JDBC com o MySQL lendo as credenciais de `config.properties`. |
| `src/main/java/util/SenhaUtil.java` | Geração e verificação de senhas com `PBKDF2WithHmacSHA256` (`salt:hash`). |
| `src/main/java/model/Noticia.java` | Entidade de domínio da notícia (`imagem_capa`, `categoria`, `situacao`, `dataPublicacao`, `idAutor`). |
| `src/main/java/model/CategoriaEnum.java` e `src/main/java/model/SituacaoEnum.java` | Enumerações de categoria e situação. |
| `src/main/java/dao/UsuarioDAO.java` e `src/main/java/dao/NoticiaDAO.java` | Operações de autenticação, gestão de usuários e CRUD de notícias. |
| `src/main/java/controller/FeedController.java` e `src/main/java/controller/FormNoticiaController.java` | Controladores das telas JavaFX. |
| `src/main/resources/.../FeedView.fxml` e `src/main/resources/.../FormNoticiaView.fxml` | Layouts das telas. |

---

## 5. Solução Rápida de Problemas

- **Erro de conexão com o MySQL:** verifique se o serviço do MySQL está rodando, se a porta `3306` está disponível e se `config.properties` existe na raiz com URL, usuário e senha corretos.
- **Falha de login com usuário inicial:** confira se o hash inserido em `banco_de_dados/database.sql` foi gerado com `SenhaUtil.gerarHash(...)` para a senha informada no teste.
- **Mudança no FXML ou classe não reflete ao rodar:** faça um **Rebuild** na IDE ou execute `mvn clean compile` novamente para atualizar `target/classes`.
- **Erro ao carregar view (`LoadException`):** confira se todos os `fx:id` e handlers `onAction` declarados no arquivo `.fxml` existem no respectivo controller e se o projeto foi recompilado.
- **Imagem de capa não carrega:** confira se o caminho salvo em `imagem_capa` existe no disco (por exemplo, dentro de `uploads/noticias/`) e se o formato é suportado (`.png`, `.jpg`, `.jpeg`, `.webp`).
