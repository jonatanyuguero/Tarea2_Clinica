package com.clinica.model;

import java.io.Serializable;

public class Medicamento implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idMedicamento;
    private String nombre;
    private String principioActivo;
    private double dosisMaximaDiaria;

    public Medicamento() {
    }

    public Medicamento(int idMedicamento, String nombre, String principioActivo, double dosisMaximaDiaria) {
        this.idMedicamento = idMedicamento;
        this.nombre = nombre;
        this.principioActivo = principioActivo;
        this.dosisMaximaDiaria = dosisMaximaDiaria;
    }

    public int getIdMedicamento() {
        return idMedicamento;
    }

    public void setIdMedicamento(int idMedicamento) {
        this.idMedicamento = idMedicamento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrincipioActivo() {
        return principioActivo;
    }

    public void setPrincipioActivo(String principioActivo) {
        this.principioActivo = principioActivo;
    }

    public double getDosisMaximaDiaria() {
        return dosisMaximaDiaria;
    }

    public void setDosisMaximaDiaria(double dosisMaximaDiaria) {
        this.dosisMaximaDiaria = dosisMaximaDiaria;
    }

    @Override
    public String toString() {
        return nombre + " (Principio activo: " + principioActivo + ", Dosis máx.: " + dosisMaximaDiaria + " mg)";
    }
}