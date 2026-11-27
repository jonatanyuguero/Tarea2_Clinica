package com.clinica.model;

import java.io.Serializable;

public class Alergia implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idAlergia;
    private String nombre;
    private Medicamento medicamento;

    public Alergia() {
    }

    public Alergia(int idAlergia, String nombre, Medicamento medicamento) {
        this.idAlergia = idAlergia;
        this.nombre = nombre;
        this.medicamento = medicamento;
    }

    public int getIdAlergia() {
        return idAlergia;
    }

    public void setIdAlergia(int idAlergia) {
        this.idAlergia = idAlergia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }

    @Override
    public String toString() {
        return "ID: " + idAlergia + " | Alergia: " + nombre + " | Medicamento: " + medicamento;
    }
}