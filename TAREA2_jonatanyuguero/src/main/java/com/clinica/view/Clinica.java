package com.clinica.view;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.clinica.model.Alergia;
import com.clinica.model.Cirujano;
import com.clinica.model.Enfermeria;
import com.clinica.model.Especialidad;
import com.clinica.model.Paciente;
import com.clinica.model.Perfil;
import com.clinica.model.Secretariado;
import com.clinica.model.Sesion;
import com.clinica.model.Usuario;
import com.clinica.service.AlergiaService;
import com.clinica.service.EmpleadoService;
import com.clinica.service.PacienteService;
import com.clinica.service.UsuarioService;
import com.clinica.util.ConexionBD;

public class Clinica {

    private final Sesion sesion;
    private final UsuarioService usuarioService;
    private final EmpleadoService empleadoService;
    private final AlergiaService alergiaService;
    private final PacienteService pacienteService;

    public Clinica() {
        this.sesion = new Sesion();
        this.usuarioService = new UsuarioService(sesion);
        this.empleadoService = new EmpleadoService();
        this.alergiaService = new AlergiaService();
        this.pacienteService = new PacienteService();
    }

    public static void main(String[] args) {
        Clinica app = new Clinica();
        app.ejecutar();
    }

    public void ejecutar() {
        boolean salir = false;
        System.out.println("=== SISTEMA DE GESTIÓN DE LA CLÍNICA ===");

        while (!salir) {
            Perfil perfil = sesion.getPerfilActual();
            switch (perfil) {
                case INVITADO:
                    salir = mostrarMenuInvitado();
                    break;
                case SECRETARIADO:
                    mostrarMenuSecretariado();
                    break;
                case ENFERMERIA:
                    mostrarMenuEnfermeria();
                    break;
                case CIRUGIA:
                    mostrarMenuCirugia();
                    break;
                case ADMIN:
                    mostrarMenuAdmin();
                    break;
            }
        }

        ConexionBD.cerrarConexion();
        System.out.println("Cerrando Aplicacion...");
    }

    //MENÚS POR PERFIL 

    private boolean mostrarMenuInvitado() {
        System.out.println("\n--- MENÚ INVITADO ---");
        System.out.println("1. Iniciar sesión (Login)");
        System.out.println("0. Salir del programa");

        int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
        switch (opcion) {
            case 1:
                procesarLogin();
                return false;
            case 0:
                return true;
            default:
                System.out.println("Opción no válida.");
                return false;
        }
    }

    private void mostrarMenuSecretariado() {
        System.out.println("\n--- MENÚ SECRETARIADO (" + sesion.getUsuarioActual().getNombrePersona() + ") ---");
        System.out.println("1. Gestionar personal de la clínica (Alta empleado)");
        System.out.println("2. Gestionar pacientes");
        System.out.println("3. Cerrar sesión (Logout)");

        int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
        switch (opcion) {
            case 1:
                procesarAltaEmpleado();
                break;
            case 2:
                mostrarSubmenuPacientes();
                break;
            case 3:
                procesarLogout();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void mostrarMenuEnfermeria() {
        System.out.println("\n--- MENÚ ENFERMERÍA (" + sesion.getUsuarioActual().getNombrePersona() + ") ---");
        System.out.println("1. Gestionar alergias y medicamentos");
        System.out.println("2. Cerrar sesión (Logout)");

        int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
        switch (opcion) {
            case 1:
                mostrarSubmenuAlergias();
                break;
            case 2:
                procesarLogout();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void mostrarMenuCirugia() {
        System.out.println("\n--- MENÚ CIRUGÍA (" + sesion.getUsuarioActual().getNombrePersona() + ") ---");
        System.out.println("1. Ver mi ficha profesional");
        System.out.println("2. Cerrar sesión (Logout)");

        int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
        switch (opcion) {
            case 1:
                procesarVerFichaCirujano();
                break;
            case 2:
                procesarLogout();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    private void mostrarMenuAdmin() {
        System.out.println("\n--- MENÚ ADMINISTRADOR GENERAL (" + sesion.getUsuarioActual().getNombrePersona() + ") ---");
        System.out.println("1. Gestionar personal de la clínica (Alta empleado)");
        System.out.println("2. Gestionar pacientes");
        System.out.println("3. Gestionar alergias y medicamentos");
        System.out.println("4. Cerrar sesión (Logout)");

        int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
        switch (opcion) {
            case 1:
                procesarAltaEmpleado();
                break;
            case 2:
                mostrarSubmenuPacientes();
                break;
            case 3:
                mostrarSubmenuAlergias();
                break;
            case 4:
                procesarLogout();
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }

    //CU1:LOGIN/LOGOUT 

    private void procesarLogin() {
        System.out.println("\n[INICIAR SESIÓN]");
        String usuario = EntradaDatos.leerTexto("Usuario: ");
        String password = EntradaDatos.leerTexto("Contraseña: ");

        try {
            Usuario logueado = usuarioService.login(usuario, password);
            System.out.println("¡Bienvenido/a, " + logueado.getNombrePersona()
                    + "! Perfil activo: " + logueado.getPerfil());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error de autenticación: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error de base de datos al iniciar sesión: " + e.getMessage());
        }
    }

    private void procesarLogout() {
        try {
            usuarioService.logout();
            System.out.println("Sesión cerrada correctamente. Has vuelto al perfil Invitado.");
        } catch (IllegalStateException e) {
            System.out.println("Aviso: " + e.getMessage());
        }
    }

    //CU2:GESTIONAR PERSONAL

    private void procesarAltaEmpleado() {
        System.out.println("\n[ALTA DE NUEVO EMPLEADO]");
        System.out.println("Selecciona el puesto:");
        System.out.println("1. Secretariado");
        System.out.println("2. Enfermería");
        System.out.println("3. Cirugía");
        System.out.println("0. Cancelar");

        int tipo = EntradaDatos.leerEntero("Puesto: ");
        if (tipo == 0) {
            return;
        }
        if (tipo < 1 || tipo > 3) {
            System.out.println("Tipo de empleado no válido.");
            return;
        }

        String nombre = EntradaDatos.leerTextoObligatorio("Nombre completo: ");
        String telefono = EntradaDatos.leerTextoObligatorio("Teléfono (9 dígitos): ");
        String email = EntradaDatos.leerTextoObligatorio("Email: ");
        String nif = EntradaDatos.leerTextoObligatorio("NIF/NIE: ");
        String direccion = EntradaDatos.leerTextoObligatorio("Dirección: ");

        String nombreUsuario = EntradaDatos.leerTextoObligatorio("Nombre de usuario (sin espacios): ");
        String password = EntradaDatos.leerTextoObligatorio("Contraseña (sin espacios): ");

        try {
            if (tipo == 1) {
                int anios = EntradaDatos.leerEntero("Años de experiencia en la clínica: ");
                if (!EntradaDatos.confirmar("¿Confirmas el registro de este empleado de Secretariado?")) {
                    System.out.println("Operación cancelada.");
                    return;
                }
                Secretariado sec = new Secretariado(0, nombre, telefono, email, nif, direccion, anios);
                empleadoService.registrarSecretariado(sec, nombreUsuario, password);

            } else if (tipo == 2) {
                String catStr = EntradaDatos.leerTextoObligatorio("Categoría (A, B o C): ");
                char cat = catStr.charAt(0);
                if (!EntradaDatos.confirmar("¿Confirmas el registro de este empleado de Enfermería?")) {
                    System.out.println("Operación cancelada.");
                    return;
                }
                Enfermeria enf = new Enfermeria(0, nombre, telefono, email, nif, direccion, cat);
                empleadoService.registrarEnfermeria(enf, nombreUsuario, password);

            } else {
                List<Especialidad> disponibles = empleadoService.listarEspecialidades();
                System.out.println("Especialidades disponibles:");
                for (Especialidad esp : disponibles) {
                    System.out.println("  " + esp);
                }

                List<Especialidad> seleccionadas = new ArrayList<>();
                boolean seguir = true;
                while (seguir) {
                    int idEsp = EntradaDatos.leerEntero("Introduce el ID de una especialidad a asignar: ");
                    Especialidad encontrada = null;
                    for (Especialidad esp : disponibles) {
                        if (esp.getIdEspecialidad() == idEsp) {
                            encontrada = esp;
                            break;
                        }
                    }
                    if (encontrada == null) {
                        System.out.println("ID de especialidad no válido.");
                    } else {
                        seleccionadas.add(encontrada);
                        System.out.println("Especialidad añadida: " + encontrada.getNombre());
                    }
                    seguir = EntradaDatos.confirmar("¿Deseas añadir otra especialidad?");
                }

                if (!EntradaDatos.confirmar("¿Confirmas el registro de este Cirujano?")) {
                    System.out.println("Operación cancelada.");
                    return;
                }
                Cirujano cir = new Cirujano(0, nombre, telefono, email, nif, direccion);
                cir.setEspecialidades(seleccionadas);
                empleadoService.registrarCirujano(cir, nombreUsuario, password);
            }

            System.out.println("Empleado y credenciales registrados correctamente en la base de datos.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error en la base de datos al registrar empleado: " + e.getMessage());
        }
    }

    //CU3:GESTIONAR ALERGIAS (FICHEROS BINARIOS)

    private void mostrarSubmenuAlergias() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE ALERGIAS Y MEDICAMENTOS ---");
            System.out.println("1. Ver alergias registradas (CU3A)");
            System.out.println("2. Nueva alergia a medicamento (CU3B)");
            System.out.println("3. Editar alergia existente (CU3C)");
            System.out.println("0. Volver");

            int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
            switch (opcion) {
                case 1:
                    listarAlergias();
                    break;
                case 2:
                    crearAlergia();
                    break;
                case 3:
                    editarAlergia();
                    break;
                case 0:
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private void listarAlergias() {
        System.out.println("\n[LISTADO DE ALERGIAS]");
        try {
            List<Alergia> alergias = alergiaService.listarAlergias();
            if (alergias.isEmpty()) {
                System.out.println("No hay alergias registradas en el sistema.");
                return;
            }
            for (Alergia a : alergias) {
                System.out.println(a);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al leer los ficheros de alergias: " + e.getMessage());
        }
    }

    private void crearAlergia() {
        System.out.println("\n[NUEVA ALERGIA A MEDICAMENTO]");
        String nombreAlergia = EntradaDatos.leerTextoObligatorio("Nombre de la alergia: ");
        String nombreMed = EntradaDatos.leerTextoObligatorio("Nombre del medicamento: ");
        String principioActivo = EntradaDatos.leerTextoObligatorio("Principio activo: ");
        double dosisMax = EntradaDatos.leerDouble("Dosis máxima diaria (mg): ");

        if (!EntradaDatos.confirmar("¿Confirmas el guardado de esta nueva alergia?")) {
            System.out.println("Operación cancelada.");
            return;
        }

        try {
            Alergia creada = alergiaService.crearAlergia(nombreAlergia, nombreMed, principioActivo, dosisMax);
            System.out.println("Alergia creada correctamente: " + creada);
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al guardar el fichero binario de alergia: " + e.getMessage());
        }
    }

    private void editarAlergia() {
        System.out.println("\n[EDITAR ALERGIA]");
        listarAlergias();

        int id = EntradaDatos.leerEntero("Introduce el ID de la alergia a editar (0 para cancelar): ");
        if (id == 0) {
            return;
        }

        try {
            Alergia actual = alergiaService.buscarPorId(id);
            if (actual == null) {
                System.out.println("No existe ninguna alergia con ID " + id);
                return;
            }

            System.out.println("Datos actuales -> " + actual);
            String nombreAlergia = EntradaDatos.leerTextoObligatorio("Nuevo nombre de la alergia: ");
            String nombreMed = EntradaDatos.leerTextoObligatorio("Nuevo nombre del medicamento: ");
            String principioActivo = EntradaDatos.leerTextoObligatorio("Nuevo principio activo: ");
            double dosisMax = EntradaDatos.leerDouble("Nueva dosis máxima diaria (mg): ");

            if (!EntradaDatos.confirmar("¿Confirmas la actualización de esta alergia?")) {
                System.out.println("Operación cancelada.");
                return;
            }

            Alergia actualizada = alergiaService.editarAlergia(id, nombreAlergia, nombreMed, principioActivo, dosisMax);
            System.out.println("Alergia actualizada correctamente: " + actualizada);
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al actualizar el fichero binario: " + e.getMessage());
        }
    }

    //CU4:GESTIONAR PACIENTES

    private void mostrarSubmenuPacientes() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE PACIENTES ---");
            System.out.println("1. Dar de alta nuevo paciente (CU4A)");
            System.out.println("2. Modificar paciente existente (CU4A)");
            System.out.println("3. Buscar pacientes (CU4B)");
            System.out.println("0. Volver");

            int opcion = EntradaDatos.leerEntero("Selecciona una opción: ");
            switch (opcion) {
                case 1:
                    procesarAltaPaciente();
                    break;
                case 2:
                    procesarModificarPaciente();
                    break;
                case 3:
                    procesarBuscarPacientes();
                    break;
                case 0:
                    volver = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private void procesarAltaPaciente() {
        System.out.println("\n[ALTA DE PACIENTE]");
        String nombre = EntradaDatos.leerTextoObligatorio("Nombre completo: ");
        LocalDate fechaNac = EntradaDatos.leerFecha("Fecha de nacimiento (dd/MM/aaaa): ");
        String telefono = EntradaDatos.leerTextoObligatorio("Teléfono (9 dígitos): ");
        String email = EntradaDatos.leerTextoObligatorio("Email: ");
        String direccion = EntradaDatos.leerTextoObligatorio("Dirección: ");
        String nif = EntradaDatos.leerTextoObligatorio("NIF/NIE: ");
        String descHistorial = EntradaDatos.leerTexto("Descripción inicial del historial: ");

        try {
            List<Integer> idsAlergias = solicitarIdsAlergiasParaPaciente();

            if (!EntradaDatos.confirmar("¿Confirmas el alta de este paciente y su historial?")) {
                System.out.println("Operación cancelada.");
                return;
            }

            Paciente paciente = new Paciente(0, nombre, fechaNac, telefono, email, direccion, nif);
            pacienteService.registrarPaciente(paciente, descHistorial, idsAlergias);
            System.out.println("Paciente registrado correctamente con ID: " + paciente.getIdPaciente()
                    + " y Nº Historia: " + paciente.getHistorial().getNumHistoria());
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (SQLException | IOException | ClassNotFoundException e) {
            System.out.println("Error al registrar el paciente: " + e.getMessage());
        }
    }

    private void procesarModificarPaciente() {
        System.out.println("\n[MODIFICAR PACIENTE]");
        int idPaciente = EntradaDatos.leerEntero("Introduce el ID del paciente a modificar (0 para cancelar): ");
        if (idPaciente == 0) {
            return;
        }

        try {
            Paciente actual = pacienteService.buscarPorId(idPaciente);
            if (actual == null) {
                System.out.println("No existe ningún paciente con el ID " + idPaciente);
                return;
            }

            mostrarDetallePaciente(actual);
            System.out.println("\nIntroduce los nuevos datos del paciente:");
            String nombre = EntradaDatos.leerTextoObligatorio("Nombre completo: ");
            LocalDate fechaNac = EntradaDatos.leerFecha("Fecha de nacimiento (dd/MM/aaaa): ");
            String telefono = EntradaDatos.leerTextoObligatorio("Teléfono (9 dígitos): ");
            String email = EntradaDatos.leerTextoObligatorio("Email: ");
            String direccion = EntradaDatos.leerTextoObligatorio("Dirección: ");
            String nif = EntradaDatos.leerTextoObligatorio("NIF/NIE: ");
            String descHistorial = EntradaDatos.leerTexto("Descripción del historial: ");

            List<Integer> idsAlergias = solicitarIdsAlergiasParaPaciente();

            if (!EntradaDatos.confirmar("¿Confirmas la modificación de este paciente?")) {
                System.out.println("Operación cancelada.");
                return;
            }

            Paciente modificado = new Paciente(idPaciente, nombre, fechaNac, telefono, email, direccion, nif);
            pacienteService.modificarPaciente(modificado, descHistorial, idsAlergias);
            System.out.println("Paciente modificado correctamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error de validación: " + e.getMessage());
        } catch (SQLException | IOException | ClassNotFoundException e) {
            System.out.println("Error al modificar el paciente: " + e.getMessage());
        }
    }

    private List<Integer> solicitarIdsAlergiasParaPaciente() throws IOException, ClassNotFoundException {
        List<Integer> ids = new ArrayList<>();
        List<Alergia> disponibles = alergiaService.listarAlergias();

        if (disponibles.isEmpty()) {
            System.out.println("Aviso: No hay alergias registradas en el sistema todavía.");
            return ids;
        }

        if (!EntradaDatos.confirmar("¿El paciente tiene alergias a medicamentos?")) {
            return ids;
        }

        System.out.println("Alergias disponibles en el sistema:");
        for (Alergia a : disponibles) {
            System.out.println("  " + a);
        }

        boolean agregarMas = true;
        while (agregarMas) {
            int idAlergia = EntradaDatos.leerEntero("Introduce el ID de la alergia: ");
            ids.add(idAlergia);
            agregarMas = EntradaDatos.confirmar("¿Deseas añadir otra alergia?");
        }
        return ids;
    }

    private void procesarBuscarPacientes() {
        System.out.println("\n[BÚSQUEDA DE PACIENTES]");
        System.out.println("Deja en blanco (pulsa Enter) los criterios por los que NO quieras filtrar:");

        String nombre = EntradaDatos.leerTexto("Filtrar por nombre: ");
        String telefono = EntradaDatos.leerTexto("Filtrar por teléfono: ");
        String email = EntradaDatos.leerTexto("Filtrar por email: ");
        String nif = EntradaDatos.leerTexto("Filtrar por NIF/NIE: ");

        try {
            List<Paciente> encontrados = pacienteService.buscarPacientes(nombre, telefono, email, nif);
            if (encontrados.isEmpty()) {
                System.out.println("No se encontraron pacientes que coincidan con los filtros aplicados.");
                return;
            }

            System.out.println("\nSe encontraron " + encontrados.size() + " paciente(s):");
            for (Paciente p : encontrados) {
                mostrarDetallePaciente(p);
            }
        } catch (SQLException | IOException | ClassNotFoundException e) {
            System.out.println("Error al buscar pacientes: " + e.getMessage());
        }
    }

    private void mostrarDetallePaciente(Paciente p) {
        System.out.println("--------------------------------------------------");
        System.out.println("ID Paciente: " + p.getIdPaciente() + " | Nombre: " + p.getNombreCompleto());
        System.out.println("NIF/NIE: " + p.getNifNie() + " | Fecha Nac.: " + EntradaDatos.formatearFecha(p.getFechaNacimiento()));
        System.out.println("Teléfono: " + p.getTelefono() + " | Email: " + p.getEmail());
        System.out.println("Dirección: " + p.getDireccion());

        if (p.getHistorial() != null) {
            System.out.println("Nº Historia: " + p.getHistorial().getNumHistoria()
                    + " | Descripción: " + p.getHistorial().getDescripcion());
            List<Alergia> alergias = p.getHistorial().getAlergias();
            if (alergias == null || alergias.isEmpty()) {
                System.out.println("Alergias: Ninguna");
            } else {
                System.out.println("Alergias registradas:");
                for (Alergia a : alergias) {
                    System.out.println("   * " + a);
                }
            }
        }
        System.out.println("--------------------------------------------------");
    }

    //CU6:VER FICHA CIRUJANO

    private void procesarVerFichaCirujano() {
        System.out.println("\n[MI FICHA PROFESIONAL]");
        Integer idEmpleado = sesion.getUsuarioActual().getIdEmpleado();
        if (idEmpleado == null) {
            System.out.println("No hay un empleado asociado a esta sesión.");
            return;
        }

        try {
            Cirujano cirujano = empleadoService.obtenerFichaCirujano(idEmpleado);
            System.out.println("--------------------------------------------------");
            System.out.println("ID Empleado: " + cirujano.getIdEmpleado());
            System.out.println("Nombre completo: " + cirujano.getNombreCompleto());
            System.out.println("NIF/NIE: " + cirujano.getNifNie());
            System.out.println("Teléfono: " + cirujano.getTelefono());
            System.out.println("Email: " + cirujano.getEmail());
            System.out.println("Dirección: " + cirujano.getDireccion());
            System.out.println("Especialidades médicas:");
            for (Especialidad esp : cirujano.getEspecialidades()) {
                System.out.println("   * " + esp);
            }
            System.out.println("--------------------------------------------------");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error en la base de datos al consultar la ficha: " + e.getMessage());
        }
    }
}