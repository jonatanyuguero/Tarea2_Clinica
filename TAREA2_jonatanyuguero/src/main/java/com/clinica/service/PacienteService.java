package com.clinica.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.clinica.dao.AlergiaDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.model.Alergia;
import com.clinica.model.Historial;
import com.clinica.model.Paciente;

public class PacienteService {

    private final PacienteDAO pacienteDAO;
    private final AlergiaDAO alergiaDAO;

    public PacienteService() {
        this.pacienteDAO = new PacienteDAO();
        this.alergiaDAO = new AlergiaDAO();
    }

    public void registrarPaciente(Paciente paciente, String descripcionHistorial, List<Integer> idsAlergias)
            throws SQLException, IOException, ClassNotFoundException {
        validarPaciente(paciente, null);

        List<Alergia> alergiasValidas = resolverAlergiasPorIds(idsAlergias);

        Historial historial = new Historial();
        historial.setDescripcion(descripcionHistorial != null ? descripcionHistorial : "");
        historial.setAlergias(alergiasValidas);
        paciente.setHistorial(historial);

        pacienteDAO.insertarPaciente(paciente);
    }

    public void modificarPaciente(Paciente paciente, String descripcionHistorial, List<Integer> idsAlergias)
            throws SQLException, IOException, ClassNotFoundException {
        Paciente existente = pacienteDAO.buscarPorId(paciente.getIdPaciente());
        if (existente == null) {
            throw new IllegalArgumentException("No existe ningún paciente con ID " + paciente.getIdPaciente());
        }

        validarPaciente(paciente, paciente.getIdPaciente());
        List<Alergia> alergiasValidas = resolverAlergiasPorIds(idsAlergias);

        Historial historial = existente.getHistorial();
        historial.setDescripcion(descripcionHistorial != null ? descripcionHistorial : "");
        historial.setAlergias(alergiasValidas);
        paciente.setHistorial(historial);

        pacienteDAO.modificarPaciente(paciente);
    }

    public Paciente buscarPorId(int idPaciente) throws SQLException, IOException, ClassNotFoundException {
        Paciente paciente = pacienteDAO.buscarPorId(idPaciente);
        if (paciente != null) {
            completarAlergiasDesdeFicheros(paciente);
        }
        return paciente;
    }

    public List<Paciente> buscarPacientes(String nombre, String telefono, String email, String nifNie)
            throws SQLException, IOException, ClassNotFoundException {
        List<Paciente> pacientes = pacienteDAO.buscarPacientes(nombre, telefono, email, nifNie);
        for (Paciente p : pacientes) {
            completarAlergiasDesdeFicheros(p);
        }
        return pacientes;
    }

    private void validarPaciente(Paciente p, Integer idExcluir) throws SQLException {
        if (p == null) {
            throw new IllegalArgumentException("Los datos del paciente son obligatorios.");
        }
        if (p.getNombreCompleto() == null || p.getNombreCompleto().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del paciente es obligatorio.");
        }
        if (p.getFechaNacimiento() == null || p.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria y no puede ser futura.");
        }
        if (p.getTelefono() == null || !p.getTelefono().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        if (p.getEmail() == null || !p.getEmail().contains("@")) {
            throw new IllegalArgumentException("El email del paciente no es válido.");
        }
        if (p.getDireccion() == null || p.getDireccion().isEmpty()) {
            throw new IllegalArgumentException("La dirección del paciente es obligatoria.");
        }
        if (p.getNifNie() == null || p.getNifNie().isEmpty()) {
            throw new IllegalArgumentException("El NIF/NIE del paciente es obligatorio.");
        }

        String nif = p.getNifNie().toUpperCase();
        p.setNifNie(nif);

        if (pacienteDAO.existeNif(nif, idExcluir)) {
            throw new IllegalArgumentException("Ya existe otro paciente con el NIF/NIE: " + nif);
        }
    }

    private List<Alergia> resolverAlergiasPorIds(List<Integer> idsAlergias) throws IOException, ClassNotFoundException {
        List<Alergia> resultado = new ArrayList<>();
        if (idsAlergias == null || idsAlergias.isEmpty()) {
            return resultado;
        }

        Set<Integer> procesados = new HashSet<>();
        for (Integer id : idsAlergias) {
            if (id != null && procesados.add(id)) {
                Alergia alergia = alergiaDAO.buscarPorId(id);
                if (alergia == null) {
                    throw new IllegalArgumentException("No existe ninguna alergia registrada con ID: " + id);
                }
                resultado.add(alergia);
            }
        }
        return resultado;
    }

    private void completarAlergiasDesdeFicheros(Paciente paciente) throws IOException, ClassNotFoundException {
        if (paciente.getHistorial() == null) {
            return;
        }
        List<Alergia> completas = new ArrayList<>();
        for (Alergia ref : paciente.getHistorial().getAlergias()) {
            Alergia completa = alergiaDAO.buscarPorId(ref.getIdAlergia());
            if (completa != null) {
                completas.add(completa);
            } else {
                ref.setNombre("Alergia ID " + ref.getIdAlergia() + " (fichero no encontrado)");
                completas.add(ref);
            }
        }
        paciente.getHistorial().setAlergias(completas);
    }
}