package br.com.museutrezedemaio.modulonoticiasmuseu;

import model.Usuario;

/*
 * Mantém em memória o estado da sessão ativa durante a execução da aplicação.
 * Armazena de forma estática o usuário autenticado e oferece métodos simples para
 * iniciar a sessão, consultar quem está logado, verificar se há sessão ativa e
 * encerrar o acesso quando o usuário sai.
 */
public class SessaoUsuario {
    // Guarda a referência do usuário atualmente autenticado na aplicação
    private static Usuario usuarioLogado;

    // Registra o usuário autenticado como dono da sessão atual
    public static void iniciarSessao(Usuario usuario) {
        usuarioLogado = usuario;
    }

    // Retorna o usuário logado no momento, ou null se não houver sessão aberta
    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    // Indica se existe algum usuário autenticado na sessão
    public static boolean estaLogado() {
        return usuarioLogado != null;
    }

    // Limpa os dados da sessão atual ao realizar logout
    public static void encerrarSessao() {
        usuarioLogado = null;
    }
}