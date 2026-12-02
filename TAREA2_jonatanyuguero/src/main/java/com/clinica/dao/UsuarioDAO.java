package com.clinica.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.clinica.model.Perfil;
import com.clinica.model.Usuario;
import com.clinica.util.ConexionBD;

public class UsuarioDAO {

    public Usuario autenticar(String nombreUsuario, String password) throws SQLException {
        String sql = "SELECT u.id_usuario, u.nombre_usuario, u.password, u.perfil, u.id_empleado, e.nombre_completo "
                   + "FROM usuario u "
                   + "INNER JOIN empleado e ON u.id_empleado = e.id_empleado "
                   + "WHERE u.nombre_usuario = ? AND u.password = ?";

        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setNombreUsuario(rs.getString("nombre_usuario"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setPerfil(Perfil.valueOf(rs.getString("perfil")));
                    usuario.setIdEmpleado(rs.getInt("id_empleado"));
                    usuario.setNombrePersona(rs.getString("nombre_completo"));
                    return usuario;
                }
            }
        }
        return null;
    }

    public boolean existeNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE nombre_usuario = ?";
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}