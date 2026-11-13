package util;

import java.util.Scanner;

public final class Consola {

    private static final Scanner ENTRADA = new Scanner(System.in);

    private Consola() {
    }

    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return ENTRADA.nextLine().trim();
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            String linea = leerTexto(mensaje);
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida: escriba un numero entero.");
            }
        }
    }

    public static double leerDecimal(String mensaje) {
        while (true) {
            String linea = leerTexto(mensaje).replace(',', '.');
            try {
                return Double.parseDouble(linea);
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida: escriba un numero (ejemplo 3.5).");
            }
        }
    }

    public static void pausar() {
        System.out.print("\nPresione ENTER para continuar...");
        ENTRADA.nextLine();
    }
}