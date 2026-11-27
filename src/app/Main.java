package app;

import java.util.NoSuchElementException;

import util.Consola;

public class Main {

    public static void main(String[] args) {
        System.out.println("PLANIFICACION ACADEMICA - Proyecto Final Estructuras de Datos");
        SistemaAcademico sistema = new SistemaAcademico();
        try {
            String r = Consola.leerTexto("Cargar datos de ejemplo (estudiantes y materias)? (s/n): ");
            if (r.equalsIgnoreCase("s")) {
                sistema.cargarDatosDemo();
                System.out.println("Datos de ejemplo cargados.");
            }
            new Menu(sistema).iniciar();
        } catch (NoSuchElementException e) {
            System.out.println("\n(Fin de la entrada, cerrando el programa)");
        }
    }
}