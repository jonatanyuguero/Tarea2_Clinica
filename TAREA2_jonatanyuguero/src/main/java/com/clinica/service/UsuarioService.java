package com.clinica.service;

import java.sql.SQLException;

import com.clinica.dao.UsuarioDAO;
import com.clinica.model.Perfil;
import com.clinica.model.Sesion;
import com.clinica.model.Usuario;
import com.clinica.util.ConexionBD;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final Sesion sesion;

    public UsuarioService(Sesion sesion) {
        this.usuarioDAO = new UsuarioDAO();
        this.sesion = sesion;
    }

    public Sesion getSesion() {
        return sesion;
    }

    public Usuario login(String nombreUsuario, String password) throws SQLException {
        if (sesion.estaAutenticado()) {
            throw new IllegalStateException("Ya hay una sesión iniciada. Debes cerrar sesión antes de volver a autenticarte.");
        }

        if (nombreUsuario == null || nombreUsuario.isEmpty()
                || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario y la contraseña no pueden estar vacíos.");
        }

        String adminUser = ConexionBD.getPropiedad("admin.user");
        String adminPass = ConexionBD.getPropiedad("admin.password");

        if (nombreUsuario.equals(adminUser) && password.equals(adminPass)) {
            Usuario admin = new Usuario(0, adminUser, adminPass, "Administrador General", Perfil.ADMIN, null);
            sesion.iniciarSesion(admin);
            return admin;
        }

        Usuario usuarioBD = usuarioDAO.autenticar(nombreUsuario, password);
        if (usuarioBD == null) {
            throw new IllegalArgumentException("Credenciales incorrectas.");
        }

        sesion.iniciarSesion(usuarioBD);
        return usuarioBD;
    }

    public void logout() {
        if (!sesion.estaAutenticado()) {
            throw new IllegalStateException("No hay ninguna sesión activa para cerrar.");
        }
        sesion.cerrarSesion();
    }
}