package com.clinica.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.clinica.model.Alergia;
import com.clinica.model.Historial;
import com.clinica.model.Paciente;
import com.clinica.util.ConexionBD;

public class PacienteDAO {

    public boolean existeNif(String nifNie, Integer idPacienteExcluir) throws SQLException {
        String sql = "SELECT 1 FROM paciente WHERE nif_nie = ?"
                   + (idPacienteExcluir != null ? " AND id_paciente <> ?" : "");
        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nifNie);
            if (idPacienteExcluir != null) {
                ps.setInt(2, idPacienteExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insertarPaciente(Paciente paciente) throws SQLException {
        String sqlPaciente = "INSERT INTO paciente (nombre_completo, fecha_nacimiento, telefono, email, direccion, nif_nie) "
                           + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlHistorial = "INSERT INTO historial (descripcion, id_paciente) VALUES (?, ?)";
        String sqlHistAlergia = "INSERT INTO historial_alergia (num_historia, id_alergia) VALUES (?, ?)";

        Connection con = ConexionBD.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            int idPaciente;
            try (PreparedStatement psPac = con.prepareStatement(sqlPaciente, Statement.RETURN_GENERATED_KEYS)) {
                psPac.setString(1, paciente.getNombreCompleto());
                psPac.setDate(2, Date.valueOf(paciente.getFechaNacimiento()));
                psPac.setString(3, paciente.getTelefono());
                psPac.setString(4, paciente.getEmail());
                psPac.setString(5, paciente.getDireccion());
                psPac.setString(6, paciente.getNifNie());
                psPac.executeUpdate();

                try (ResultSet rs = psPac.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("No se pudo obtener el ID del paciente.");
                    }
                    idPaciente = rs.getInt(1);
                    paciente.setIdPaciente(idPaciente);
                }
            }

            Historial historial = paciente.getHistorial();
            int numHistoria;
            try (PreparedStatement psHist = con.prepareStatement(sqlHistorial, Statement.RETURN_GENERATED_KEYS)) {
                psHist.setString(1, historial.getDescripcion());
                psHist.setInt(2, idPaciente);
                psHist.executeUpdate();

                try (ResultSet rs = psHist.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("No se pudo obtener el número de historia.");
                    }
                    numHistoria = rs.getInt(1);
                    historial.setNumHistoria(numHistoria);
                    historial.setIdPaciente(idPaciente);
                }
            }

            if (historial.getAlergias() != null && !historial.getAlergias().isEmpty()) {
                try (PreparedStatement psAl = con.prepareStatement(sqlHistAlergia)) {
                    for (Alergia al : historial.getAlergias()) {
                        psAl.setInt(1, numHistoria);
                        psAl.setInt(2, al.getIdAlergia());
                        psAl.executeUpdate();
                    }
                }
            }

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    public void modificarPaciente(Paciente paciente) throws SQLException {
        String sqlPaciente = "UPDATE paciente SET nombre_completo = ?, fecha_nacimiento = ?, telefono = ?, "
                           + "email = ?, direccion = ?, nif_nie = ? WHERE id_paciente = ?";
        String sqlHistorial = "UPDATE historial SET descripcion = ? WHERE num_historia = ?";
        String sqlBorrarAlergias = "DELETE FROM historial_alergia WHERE num_historia = ?";
        String sqlInsertarAlergia = "INSERT INTO historial_alergia (num_historia, id_alergia) VALUES (?, ?)";

        Connection con = ConexionBD.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            try (PreparedStatement psPac = con.prepareStatement(sqlPaciente)) {
                psPac.setString(1, paciente.getNombreCompleto());
                psPac.setDate(2, Date.valueOf(paciente.getFechaNacimiento()));
                psPac.setString(3, paciente.getTelefono());
                psPac.setString(4, paciente.getEmail());
                psPac.setString(5, paciente.getDireccion());
                psPac.setString(6, paciente.getNifNie());
                psPac.setInt(7, paciente.getIdPaciente());
                psPac.executeUpdate();
            }

            Historial historial = paciente.getHistorial();
            try (PreparedStatement psHist = con.prepareStatement(sqlHistorial)) {
                psHist.setString(1, historial.getDescripcion());
                psHist.setInt(2, historial.getNumHistoria());
                psHist.executeUpdate();
            }

            try (PreparedStatement psDel = con.prepareStatement(sqlBorrarAlergias)) {
                psDel.setInt(1, historial.getNumHistoria());
                psDel.executeUpdate();
            }

            if (historial.getAlergias() != null && !historial.getAlergias().isEmpty()) {
                try (PreparedStatement psIns = con.prepareStatement(sqlInsertarAlergia)) {
                    for (Alergia al : historial.getAlergias()) {
                        psIns.setInt(1, historial.getNumHistoria());
                        psIns.setInt(2, al.getIdAlergia());
                        psIns.executeUpdate();
                    }
                }
            }

            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    public Paciente buscarPorId(int idPaciente) throws SQLException {
        String sql = "SELECT p.id_paciente, p.nombre_completo, p.fecha_nacimiento, p.telefono, p.email, p.direccion, p.nif_nie, "
                   + "h.num_historia, h.descripcion "
                   + "FROM paciente p "
                   + "INNER JOIN historial h ON p.id_paciente = h.id_paciente "
                   + "WHERE p.id_paciente = ?";

        Connection con = ConexionBD.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPacienteConHistorial(rs);
                }
            }
        }
        return null;
    }

    public List<Paciente> buscarPacientes(String nombre, String telefono, String email, String nifNie) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT p.id_paciente, p.nombre_completo, p.fecha_nacimiento, p.telefono, p.email, p.direccion, p.nif_nie, "
          + "h.num_historia, h.descripcion "
          + "FROM paciente p "
          + "INNER JOIN historial h ON p.id_paciente = h.id_paciente "
          + "WHERE 1=1 "
        );

        List<String> parametros = new ArrayList<>();

        if (nombre != null && !nombre.isBlank()) {
            sql.append("AND p.nombre_completo LIKE ? ");
            parametros.add("%" + nombre.trim() + "%");
        }
        if (telefono != null && !telefono.isBlank()) {
            sql.append("AND p.telefono LIKE ? ");
            parametros.add("%" + telefono.trim() + "%");
        }
        if (email != null && !email.isBlank()) {
            sql.append("AND p.email LIKE ? ");
            parametros.add("%" + email.trim() + "%");
        }
        if (nifNie != null && !nifNie.isBlank()) {
            sql.append("AND p.nif_nie LIKE ? ");
            parametros.add("%" + nifNie.trim() + "%");
        }

        sql.append("ORDER BY p.id_paciente ASC");

        List<Paciente> resultados = new ArrayList<>();
        Connection con = ConexionBD.getConexion();

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearPacienteConHistorial(rs));
                }
            }
        }
        return resultados;
    }

    private Paciente mapearPacienteConHistorial(ResultSet rs) throws SQLException {
        Paciente p = new Paciente(
            rs.getInt("id_paciente"),
            rs.getString("nombre_completo"),
            rs.getDate("fecha_nacimiento").toLocalDate(),
            rs.getString("telefono"),
            rs.getString("email"),
            rs.getString("direccion"),
            rs.getString("nif_nie")
        );

        Historial h = new Historial(
            rs.getInt("num_historia"),
            rs.getString("descripcion"),
            p.getIdPaciente()
        );
        h.setAlergias(obtenerAlergiasDeHistorial(h.getNumHistoria()));
        p.setHistorial(h);
        return p;
    }

    private List<Alergia> obtenerAlergiasDeHistorial(int numHistoria) throws SQLException {
        List<Alergia> alergias = new ArrayList<>();
        String sql = "SELECT id_alergia FROM historial_alergia WHERE num_historia = ? ORDER BY id_alergia ASC";
        Connection con = ConexionBD.getConexion();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Alergia a = new Alergia();
                    a.setIdAlergia(rs.getInt("id_alergia"));
                    alergias.add(a);
                }
            }
        }
        return alergias;
    }
}