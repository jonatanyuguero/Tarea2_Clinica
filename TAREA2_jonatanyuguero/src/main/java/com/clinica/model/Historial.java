package com.clinica.model;

import java.util.ArrayList;
import java.util.List;

public class Historial {
    private int numHistoria;
    private String descripcion;
    private int idPaciente;
    private List<Alergia> alergias = new ArrayList<>();

    public Historial() {
    }

    public Historial(int numHistoria, String descripcion, int idPaciente) {
        this.numHistoria = numHistoria;
        this.descripcion = descripcion;
        this.idPaciente = idPaciente;
    }

    public int getNumHistoria() {
        return numHistoria;
    }

    public void setNumHistoria(int numHistoria) {
        this.numHistoria = numHistoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public List<Alergia> getAlergias() {
        return alergias;
    }

    public void setAlergias(List<Alergia> alergias) {
        this.alergias = alergias;
    }
}