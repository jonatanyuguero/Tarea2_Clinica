package com.clinica.model;

public class Enfermeria extends Empleado {
    private char categoria;

    public Enfermeria() {
    }

    public Enfermeria(int idEmpleado, String nombreCompleto, String telefono, String email, String nifNie, String direccion, char categoria) {
        super(idEmpleado, nombreCompleto, telefono, email, nifNie, direccion);
        this.categoria = categoria;
    }

    public char getCategoria() {
        return categoria;
    }

    public void setCategoria(char categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return super.toString() + " | Puesto: Enfermería (Categoría " + categoria + ")";
    }
}