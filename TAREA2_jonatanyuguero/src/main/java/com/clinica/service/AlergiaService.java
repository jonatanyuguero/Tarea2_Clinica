package com.clinica.service;

import java.io.IOException;
import java.util.List;

import com.clinica.dao.AlergiaDAO;
import com.clinica.model.Alergia;
import com.clinica.model.Medicamento;

public class AlergiaService {

    private final AlergiaDAO alergiaDAO;

    public AlergiaService() {
        this.alergiaDAO = new AlergiaDAO();
    }

    public List<Alergia> listarAlergias() throws IOException, ClassNotFoundException {
        return alergiaDAO.listarTodas();
    }

    public Alergia buscarPorId(int idAlergia) throws IOException, ClassNotFoundException {
        return alergiaDAO.buscarPorId(idAlergia);
    }

    public Alergia crearAlergia(String nombreAlergia, String nombreMedicamento, String principioActivo, double dosisMaxima)
            throws IOException, ClassNotFoundException {
        validarDatosAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);

        int nuevoId = alergiaDAO.obtenerSiguienteId();
        Medicamento medicamento = new Medicamento(
            nuevoId,
            nombreMedicamento,
            principioActivo,
            dosisMaxima
        );
        Alergia alergia = new Alergia(nuevoId, nombreAlergia, medicamento);

        alergiaDAO.guardar(alergia);
        return alergia;
    }

    public Alergia editarAlergia(int idAlergia, String nombreAlergia, String nombreMedicamento, String principioActivo, double dosisMaxima)
            throws IOException, ClassNotFoundException {
        Alergia existente = alergiaDAO.buscarPorId(idAlergia);
        if (existente == null) {
            throw new IllegalArgumentException("No existe ninguna alergia con el ID " + idAlergia);
        }

        validarDatosAlergia(nombreAlergia, nombreMedicamento, principioActivo, dosisMaxima);

        existente.setNombre(nombreAlergia);
        Medicamento med = existente.getMedicamento();
        if (med == null) {
            med = new Medicamento();
            med.setIdMedicamento(idAlergia);
            existente.setMedicamento(med);
        }
        med.setNombre(nombreMedicamento);
        med.setPrincipioActivo(principioActivo);
        med.setDosisMaximaDiaria(dosisMaxima);

        alergiaDAO.guardar(existente);
        return existente;
    }

    private void validarDatosAlergia(String nombreAlergia, String nombreMedicamento, String principioActivo, double dosisMaxima) {
        if (nombreAlergia == null || nombreAlergia.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la alergia es obligatorio.");
        }
        if (nombreMedicamento == null || nombreMedicamento.isEmpty()) {
            throw new IllegalArgumentException("El nombre del medicamento es obligatorio.");
        }
        if (principioActivo == null || principioActivo.isEmpty()) {
            throw new IllegalArgumentException("El principio activo es obligatorio.");
        }
        if (dosisMaxima <= 0) {
            throw new IllegalArgumentException("La dosis máxima diaria debe ser mayor que 0 mg.");
        }
    }
}