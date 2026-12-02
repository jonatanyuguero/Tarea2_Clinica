package com.clinica.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class EntradaDatos {

    private static final Scanner SC = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return SC.nextLine();
    }

    public static String leerTextoObligatorio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SC.nextLine();
            if (entrada != null && !entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("Error: Este campo es obligatorio.");
        }
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SC.nextLine();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Error: Introduce un número entero válido.");
            }
        }
    }

    public static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SC.nextLine().replace(',', '.');
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Error: Introduce un número decimal válido.");
            }
        }
    }

    public static LocalDate leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SC.nextLine();
            try {
                return LocalDate.parse(entrada, FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                System.out.println("Error: Formato incorrecto. Usa dd/MM/aaaa (ej: 15/04/1995).");
            }
        }
    }

    public static boolean confirmar(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (S/N): ");
            String resp = SC.nextLine().toUpperCase();
            if (resp.equals("S")) {
                return true;
            }
            if (resp.equals("N")) {
                return false;
            }
            System.out.println("Error: Responde S o N.");
        }
    }

    public static String formatearFecha(LocalDate fecha) {
        return fecha != null ? fecha.format(FORMATO_FECHA) : "";
    }
}