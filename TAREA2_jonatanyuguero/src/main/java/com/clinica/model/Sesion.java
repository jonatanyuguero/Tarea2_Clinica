package com.clinica.model;

public class Sesion {
    private Usuario usuarioActual;

    public Sesion() {
        cerrarSesion();
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public Perfil getPerfilActual() {
        return usuarioActual != null ? usuarioActual.getPerfil() : Perfil.INVITADO;
    }

    public boolean estaAutenticado() {
        return usuarioActual != null && usuarioActual.getPerfil() != Perfil.INVITADO;
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public void cerrarSesion() {
        this.usuarioActual = new Usuario(0, "invitado", "", "Invitado", Perfil.INVITADO, null);
    }
}