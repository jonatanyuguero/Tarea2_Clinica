package com.clinica.model;

public class Empleado {
    private int idEmpleado;
    private String nombreCompleto;
    private String telefono;
    private String email;
    private String nifNie;
    private String direccion;

    public Empleado() {
    }

    public Empleado(int idEmpleado, String nombreCompleto, String telefono, String email, String nifNie, String direccion) {
        this.idEmpleado = idEmpleado;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.email = email;
        this.nifNie = nifNie;
        this.direccion = direccion;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNifNie() {
        return nifNie;
    }

    public void setNifNie(String nifNie) {
        this.nifNie = nifNie;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public String toString() {
        return "ID: " + idEmpleado + " | Nombre: " + nombreCompleto + " | NIF/NIE: " + nifNie
                + " | Tel: " + telefono + " | Email: " + email + " | Dir: " + direccion;
    }
}