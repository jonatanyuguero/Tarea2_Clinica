package com.clinica.model;

public class Secretariado extends Empleado {
    private int aniosExperiencia;

    public Secretariado() {
    }

    public Secretariado(int idEmpleado, String nombreCompleto, String telefono, String email, String nifNie, String direccion, int aniosExperiencia) {
        super(idEmpleado, nombreCompleto, telefono, email, nifNie, direccion);
        this.aniosExperiencia = aniosExperiencia;
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        this.aniosExperiencia = aniosExperiencia;
    }

    @Override
    public String toString() {
        return super.toString() + " | Puesto: Secretariado (" + aniosExperiencia + " años exp.)";
    }
}