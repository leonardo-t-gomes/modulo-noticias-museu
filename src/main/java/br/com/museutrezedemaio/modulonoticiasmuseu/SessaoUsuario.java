package br.com.museutrezedemaio.modulonoticiasmuseu;

import model.Usuario;

public class SessaoUsuario {
    private static Usuario usuarioLogado;

    public static void iniciarSessao(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static boolean estaLogado() {
        return usuarioLogado != null;
    }

    public static void encerrarSessao() {
        usuarioLogado = null;
    }
}
