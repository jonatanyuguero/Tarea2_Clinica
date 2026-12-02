package com.clinica.service;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.clinica.dao.EmpleadoDAO;
import com.clinica.dao.UsuarioDAO;
import com.clinica.model.Cirujano;
import com.clinica.model.Empleado;
import com.clinica.model.Enfermeria;
import com.clinica.model.Especialidad;
import com.clinica.model.Perfil;
import com.clinica.model.Secretariado;
import com.clinica.model.Usuario;
import com.clinica.util.ConexionBD;

public class EmpleadoService {

    private final EmpleadoDAO empleadoDAO;
    private final UsuarioDAO usuarioDAO;

    public EmpleadoService() {
        this.empleadoDAO = new EmpleadoDAO();
        this.usuarioDAO = new UsuarioDAO();
    }

    public List<Especialidad> listarEspecialidades() throws SQLException {
        return empleadoDAO.listarEspecialidades();
    }

    public void registrarSecretariado(Secretariado sec, String nombreUsuario, String password) throws SQLException {
        validarDatosComunesYCredenciales(sec, nombreUsuario, password);
        if (sec.getAniosExperiencia() < 0) {
            throw new IllegalArgumentException("Los años de experiencia no pueden ser negativos.");
        }

        Usuario usuario = new Usuario(0, nombreUsuario, password, sec.getNombreCompleto(), Perfil.SECRETARIADO, null);
        empleadoDAO.registrarSecretariado(sec, usuario);
    }

    public void registrarEnfermeria(Enfermeria enf, String nombreUsuario, String password) throws SQLException {
        validarDatosComunesYCredenciales(enf, nombreUsuario, password);
        char cat = Character.toUpperCase(enf.getCategoria());
        if (cat != 'A' && cat != 'B' && cat != 'C') {
            throw new IllegalArgumentException("La categoría de enfermería debe ser A, B o C.");
        }
        enf.setCategoria(cat);

        Usuario usuario = new Usuario(0, nombreUsuario, password, enf.getNombreCompleto(), Perfil.ENFERMERIA, null);
        empleadoDAO.registrarEnfermeria(enf, usuario);
    }

    public void registrarCirujano(Cirujano cir, String nombreUsuario, String password) throws SQLException {
        validarDatosComunesYCredenciales(cir, nombreUsuario, password);
        if (cir.getEspecialidades() == null || cir.getEspecialidades().isEmpty()) {
            throw new IllegalArgumentException("Un cirujano debe tener al menos una especialidad médica.");
        }

        Set<Integer> idsUnicos = new HashSet<>();
        for (Especialidad esp : cir.getEspecialidades()) {
            if (!idsUnicos.add(esp.getIdEspecialidad())) {
                throw new IllegalArgumentException("Hay especialidades duplicadas en la selección.");
            }
        }

        Usuario usuario = new Usuario(0, nombreUsuario, password, cir.getNombreCompleto(), Perfil.CIRUGIA, null);
        empleadoDAO.registrarCirujano(cir, usuario);
    }

    public Cirujano obtenerFichaCirujano(int idEmpleado) throws SQLException {
        Cirujano cirujano = empleadoDAO.obtenerFichaCirujano(idEmpleado);
        if (cirujano == null) {
            throw new IllegalArgumentException("No se encontró la ficha del cirujano en el sistema.");
        }
        return cirujano;
    }

    private void validarDatosComunesYCredenciales(Empleado emp, String nombreUsuario, String password) throws SQLException {
        if (emp == null) {
            throw new IllegalArgumentException("Los datos del empleado son obligatorios.");
        }
        if (esVacio(emp.getNombreCompleto())) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (esVacio(emp.getTelefono()) || !emp.getTelefono().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        if (esVacio(emp.getEmail()) || !emp.getEmail().contains("@")) {
            throw new IllegalArgumentException("El email introducido no es válido.");
        }
        if (esVacio(emp.getNifNie())) {
            throw new IllegalArgumentException("El NIF/NIE es obligatorio.");
        }
        if (esVacio(emp.getDireccion())) {
            throw new IllegalArgumentException("La dirección es obligatoria.");
        }

        String nif = emp.getNifNie().toUpperCase();
        emp.setNifNie(nif);

        if (empleadoDAO.existeNif(nif)) {
            throw new IllegalArgumentException("Ya existe un empleado registrado con el NIF/NIE: " + nif);
        }

        if (nombreUsuario == null || nombreUsuario.isEmpty() || contieneEspacios(nombreUsuario)) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío ni contener espacios en blanco.");
        }
        if (password == null || password.isEmpty() || contieneEspacios(password)) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía ni contener espacios en blanco.");
        }

        String adminUser = ConexionBD.getPropiedad("admin.user");
        if (nombreUsuario.equalsIgnoreCase(adminUser) || usuarioDAO.existeNombreUsuario(nombreUsuario)) {
            throw new IllegalArgumentException("El nombre de usuario '" + nombreUsuario + "' ya está en uso.");
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isEmpty();
    }

    private boolean contieneEspacios(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isWhitespace(texto.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}