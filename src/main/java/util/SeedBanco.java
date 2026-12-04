package util;

import dao.NoticiaDAO;
import dao.UsuarioDAO;
import java.time.LocalDate;
import java.util.List;
import model.CategoriaEnum;
import model.Noticia;
import model.PerfilAcessoEnum;
import model.SituacaoEnum;
import model.Usuario;

/*
 * Classe utilitária final responsável por popular o banco de dados com dados
 * iniciais (seed) quando ele ainda está vazio. Ela cria os usuários padrão
 * (administrador, editor e leitor) e insere notícias iniciais de exemplo
 * (publicadas e em rascunho) vinculadas aos autores cadastrados.
 */
public final class SeedBanco {

    private static final String SENHA_PADRAO = "Museu@123";

    // Construtor privado para impedir instanciação da classe utilitária
    private SeedBanco() {
    }

    // Verifica se há usuários e notícias no banco e insere os registros iniciais se necessário
    public static void inicializar() {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        NoticiaDAO noticiaDAO = new NoticiaDAO();

        // Cria os três perfis básicos apenas se a tabela de usuários estiver vazia
        List<Usuario> usuariosExistentes = usuarioDAO.listarTodos();
        if (usuariosExistentes.isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador Museu");
            admin.setEmail("admin@museutrezedemaio.org.br");
            admin.setPerfilAcesso(PerfilAcessoEnum.ADMINISTRADOR);
            admin.setAtivo(true);
            usuarioDAO.inserir(admin, SENHA_PADRAO);

            Usuario editor = new Usuario();
            editor.setNome("Equipe Editorial");
            editor.setEmail("editor@museutrezedemaio.org.br");
            editor.setPerfilAcesso(PerfilAcessoEnum.EDITOR);
            editor.setAtivo(true);
            usuarioDAO.inserir(editor, SENHA_PADRAO);

            Usuario leitor = new Usuario();
            leitor.setNome("Leitor Comunidade");
            leitor.setEmail("leitor@museutrezedemaio.org.br");
            leitor.setPerfilAcesso(PerfilAcessoEnum.LEITOR);
            leitor.setAtivo(true);
            usuarioDAO.inserir(leitor, SENHA_PADRAO);
        }

        // Busca os usuários cadastrados para obter IDs de autores válidos para as notícias
        List<Usuario> usuariosAtualizados = usuarioDAO.listarTodos();
        if (usuariosAtualizados.isEmpty()) {
            return;
        }

        int idAutorPrincipal = usuariosAtualizados.get(0).getId();
        int idSegundoAutor = usuariosAtualizados.size() > 1 ? usuariosAtualizados.get(1).getId() : idAutorPrincipal;

        // Popula notícias iniciais apenas se não houver notícias publicadas cadastradas
        if (noticiaDAO.getNoticia().isEmpty()) {
            noticiaDAO.inserir(new Noticia(
                    0,
                    "Memória e Preservação Afro-Brasileira em Santa Maria",
                    "Exposição destaca documentos e trajetórias históricas no acervo do museu.",
                    "O Museu Treze de Maio promove mostra com peças, registros históricos e relatos que preservam a memória e a contribuição da comunidade afro-brasileira em Santa Maria.",
                    null,
                    CategoriaEnum.EXPOSICAO.getCodigo(),
                    idAutorPrincipal,
                    LocalDate.of(2026, 12, 1),
                    SituacaoEnum.PUBLICADO
            ));

            noticiaDAO.inserir(new Noticia(
                    0,
                    "Roda de Conversa e Atividade Cultural Aberta",
                    "Encontro comunitário reúne pesquisadores, educadores e moradores locais.",
                    "A programação aberta à comunidade convida visitantes a debater história local, cultura afro-brasileira e ações educativas desenvolvidas no espaço do museu.",
                    null,
                    CategoriaEnum.EVENTO.getCodigo(),
                    idSegundoAutor,
                    LocalDate.of(2026, 11, 28),
                    SituacaoEnum.PUBLICADO
            ));

            noticiaDAO.inserir(new Noticia(
                    0,
                    "Rascunho Interno de Nova Programação",
                    "Texto em preparação pela equipe editorial antes da divulgação oficial.",
                    "Conteúdo ainda em revisão interna e não exibido no feed público enquanto permanecer em rascunho.",
                    null,
                    CategoriaEnum.AVISO.getCodigo(),
                    idSegundoAutor,
                    LocalDate.of(2026, 12, 3),
                    SituacaoEnum.RASCUNHO
            ));
        }
    }
}