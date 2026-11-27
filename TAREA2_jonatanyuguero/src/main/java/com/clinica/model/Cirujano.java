package com.clinica.model;

import java.util.ArrayList;
import java.util.List;

public class Cirujano extends Empleado {
    private List<Especialidad> especialidades = new ArrayList<>();

    public Cirujano() {
    }

    public Cirujano(int idEmpleado, String nombreCompleto, String telefono, String email, String nifNie, String direccion) {
        super(idEmpleado, nombreCompleto, telefono, email, nifNie, direccion);
    }

    public List<Especialidad> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(List<Especialidad> especialidades) {
        this.especialidades = especialidades;
    }

    @Override
    public String toString() {
        return super.toString() + " | Puesto: Cirugía | Especialidades: " + especialidades;
    }
}