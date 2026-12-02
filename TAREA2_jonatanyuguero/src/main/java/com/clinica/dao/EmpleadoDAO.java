package com.clinica.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.clinica.model.Cirujano;
import com.clinica.model.Empleado;
import com.clinica.model.Enfermeria;
import com.clinica.model.Especialidad;
import com.clinica.model.Secretariado;
import com.clinica.model.Usuario;
import com.clinica.util.ConexionBD;

public class EmpleadoDAO {

    public boolean existeNif(String nifNie) throws SQLException {
        String sql = "SELECT 1 FROM empleado WHERE nif_nie = ?";
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nifNie);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Especialidad> listarEspecialidades() throws SQLException {
        List<Especialidad> lista = new ArrayList<>();
        String sql = "SELECT id_especialidad, nombre FROM especialidad ORDER BY id_especialidad ASC";
        Connection con = ConexionBD.getConexion();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especialidad(rs.getInt("id_especialidad"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    public void registrarSecretariado(Secretariado sec, Usuario usuario) throws SQLException {
        Connection con = ConexionBD.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            int idGenerado = insertarEmpleadoBase(con, sec);

            String sqlSec = "INSERT INTO secretariado (id_empleado, anios_experiencia) VALUES (?, ?)";
            try (PreparedStatement psSec = con.prepareStatement(sqlSec)) {
                psSec.setInt(1, idGenerado);
                psSec.setInt(2, sec.getAniosExperiencia());
                psSec.executeUpdate();
            }

            insertarUsuario(con, usuario, idGenerado);
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    public void registrarEnfermeria(Enfermeria enf, Usuario usuario) throws SQLException {
        Connection con = ConexionBD.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            int idGenerado = insertarEmpleadoBase(con, enf);

            String sqlEnf = "INSERT INTO enfermeria (id_empleado, categoria) VALUES (?, ?)";
            try (PreparedStatement psEnf = con.prepareStatement(sqlEnf)) {
                psEnf.setInt(1, idGenerado);
                psEnf.setString(2, String.valueOf(enf.getCategoria()));
                psEnf.executeUpdate();
            }

            insertarUsuario(con, usuario, idGenerado);
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    public void registrarCirujano(Cirujano cir, Usuario usuario) throws SQLException {
        Connection con = ConexionBD.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            int idGenerado = insertarEmpleadoBase(con, cir);

            String sqlCir = "INSERT INTO cirujano (id_empleado) VALUES (?)";
            try (PreparedStatement psCir = con.prepareStatement(sqlCir)) {
                psCir.setInt(1, idGenerado);
                psCir.executeUpdate();
            }

            String sqlCirEsp = "INSERT INTO cirujano_especialidad (id_empleado, id_especialidad) VALUES (?, ?)";
            try (PreparedStatement psEsp = con.prepareStatement(sqlCirEsp)) {
                for (Especialidad esp : cir.getEspecialidades()) {
                    psEsp.setInt(1, idGenerado);
                    psEsp.setInt(2, esp.getIdEspecialidad());
                    psEsp.executeUpdate();
                }
            }

            insertarUsuario(con, usuario, idGenerado);
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    private int insertarEmpleadoBase(Connection con, Empleado empleado) throws SQLException {
        String sqlEmpleado = "INSERT INTO empleado (nombre_completo, telefono, email, nif_nie, direccion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement psEmp = con.prepareStatement(sqlEmpleado, Statement.RETURN_GENERATED_KEYS)) {
            psEmp.setString(1, empleado.getNombreCompleto());
            psEmp.setString(2, empleado.getTelefono());
            psEmp.setString(3, empleado.getEmail());
            psEmp.setString(4, empleado.getNifNie());
            psEmp.setString(5, empleado.getDireccion());
            psEmp.executeUpdate();

            try (ResultSet rsKeys = psEmp.getGeneratedKeys()) {
                if (!rsKeys.next()) {
                    throw new SQLException("No se pudo obtener el ID del empleado insertado.");
                }
                int idGenerado = rsKeys.getInt(1);
                empleado.setIdEmpleado(idGenerado);
                return idGenerado;
            }
        }
    }

    private void insertarUsuario(Connection con, Usuario usuario, int idEmpleado) throws SQLException {
        String sqlUsuario = "INSERT INTO usuario (nombre_usuario, password, perfil, id_empleado) VALUES (?, ?, ?, ?)";
        try (PreparedStatement psUsu = con.prepareStatement(sqlUsuario)) {
            psUsu.setString(1, usuario.getNombreUsuario());
            psUsu.setString(2, usuario.getPassword());
            psUsu.setString(3, usuario.getPerfil().name());
            psUsu.setInt(4, idEmpleado);
            psUsu.executeUpdate();
        }
    }

    public Cirujano obtenerFichaCirujano(int idEmpleado) throws SQLException {
        String sqlCirujano = "SELECT e.id_empleado, e.nombre_completo, e.telefono, e.email, e.nif_nie, e.direccion "
                           + "FROM empleado e "
                           + "INNER JOIN cirujano c ON e.id_empleado = c.id_empleado "
                           + "WHERE e.id_empleado = ?";

        String sqlEspecialidades = "SELECT esp.id_especialidad, esp.nombre "
                                 + "FROM especialidad esp "
                                 + "INNER JOIN cirujano_especialidad ce ON esp.id_especialidad = ce.id_especialidad "
                                 + "WHERE ce.id_empleado = ? "
                                 + "ORDER BY esp.id_especialidad ASC";

        Connection con = ConexionBD.getConexion();
        Cirujano cirujano = null;

        try (PreparedStatement ps = con.prepareStatement(sqlCirujano)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cirujano = new Cirujano(
                        rs.getInt("id_empleado"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("email"),
                        rs.getString("nif_nie"),
                        rs.getString("direccion")
                    );
                }
            }
        }

        if (cirujano != null) {
            List<Especialidad> especialidades = new ArrayList<>();
            try (PreparedStatement psEsp = con.prepareStatement(sqlEspecialidades)) {
                psEsp.setInt(1, idEmpleado);
                try (ResultSet rsEsp = psEsp.executeQuery()) {
                    while (rsEsp.next()) {
                        especialidades.add(new Especialidad(
                            rsEsp.getInt("id_especialidad"),
                            rsEsp.getString("nombre")
                        ));
                    }
                }
            }
            cirujano.setEspecialidades(especialidades);
        }

        return cirujano;
    }
}