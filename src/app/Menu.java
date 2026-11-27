package app;

import java.util.Locale;

import estructuras.ListaEnlazada;
import excepciones.ArchivoInvalidoException;
import excepciones.ColaDeEsperaVaciaException;
import excepciones.CupoLlenoException;
import excepciones.EstudianteNoEncontradoException;
import excepciones.HorarioConflictivoException;
import excepciones.PilaDeshacerVaciaException;
import excepciones.PreRequisitoNoAprobadoException;
import modelo.Aula;
import modelo.Estudiante;
import modelo.Facultad;
import modelo.MapaCampus;
import modelo.Materia;
import modelo.NavegadorReportes;
import util.Consola;
import util.Constantes;

// Interfaz de consola: muestra el menu, pide los datos y llama a SistemaAcademico
public class Menu {

    private final SistemaAcademico sistema;

    public Menu(SistemaAcademico sistema) {
        this.sistema = sistema;
    }

    // Ciclo principal. Las excepciones se atrapan AQUI para que el programa nunca se caiga
    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = Consola.leerEntero("Seleccione una opcion: ");
            try {
                procesarOpcion(opcion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("\nError: " + e.getMessage());
            } catch (PreRequisitoNoAprobadoException | HorarioConflictivoException
                     | EstudianteNoEncontradoException | ColaDeEsperaVaciaException
                     | CupoLlenoException | PilaDeshacerVaciaException
                     | ArchivoInvalidoException e) {
                System.out.println("\nError [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
            } catch (Exception e) {
                if (e instanceof java.util.NoSuchElementException) {
                    throw (java.util.NoSuchElementException) e;   // fin de la entrada: salir
                }
                System.out.println("\nError inesperado: " + e);
            }
            if (opcion != 22) {
                Consola.pausar();
            }
        } while (opcion != 22);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("   SISTEMA DE GESTION ACADEMICA");
        System.out.println("==============================================");
        System.out.println(" ESTUDIANTES");
        System.out.println("  1. Registrar estudiante");
        System.out.println("  2. Buscar estudiante por ID");
        System.out.println("  3. Listar todos los estudiantes");
        System.out.println("  4. Eliminar estudiante");
        System.out.println(" MATERIAS");
        System.out.println("  5. Crear materia");
        System.out.println("  6. Agregar pre-requisito a una materia");
        System.out.println("  7. Mostrar pre-requisitos de una materia");
        System.out.println(" INSCRIPCIONES");
        System.out.println("  8. Inscribir estudiante en materia");
        System.out.println("  9. Cancelar inscripcion");
        System.out.println(" 10. Mostrar cola de espera de una materia");
        System.out.println(" AULAS Y CAMPUS");
        System.out.println(" 11. Reservar / cambiar horario de un aula");
        System.out.println(" 12. Liberar horario de un aula");
        System.out.println(" 13. Consultar disponibilidad de un aula");
        System.out.println(" 14. Agregar conexion entre edificios");
        System.out.println(" 15. Calcular ruta mas corta entre edificios");
        System.out.println(" NOTAS Y REPORTES");
        System.out.println(" 16. Registrar nota");
        System.out.println(" 17. Ver reporte academico de un estudiante");
        System.out.println(" 18. Navegar entre reportes (atras / adelante)");
        System.out.println(" DESHACER / REHACER");
        System.out.println(" 19. Deshacer ultima operacion");
        System.out.println(" 20. Rehacer operacion deshecha");
        System.out.println(" CARGA MASIVA");
        System.out.println(" 21. Procesar inscripciones desde archivo CSV");
        System.out.println(" 22. Salir");
        System.out.println("----------------------------------------------");
    }

    private void procesarOpcion(int opcion) throws Exception {
        switch (opcion) {
            case 1 -> registrarEstudiante();
            case 2 -> buscarEstudiante();
            case 3 -> listarEstudiantes();
            case 4 -> eliminarEstudiante();
            case 5 -> crearMateria();
            case 6 -> agregarPrerequisito();
            case 7 -> mostrarPrerequisitos();
            case 8 -> inscribir();
            case 9 -> cancelarInscripcion();
            case 10 -> mostrarCola();
            case 11 -> reservarHorario();
            case 12 -> liberarHorario();
            case 13 -> consultarDisponibilidad();
            case 14 -> agregarConexion();
            case 15 -> calcularRuta();
            case 16 -> registrarNota();
            case 17 -> verReporte();
            case 18 -> navegarReportes();
            case 19 -> System.out.println("\nOperacion deshecha: " + sistema.deshacer());
            case 20 -> System.out.println("\nOperacion rehecha: " + sistema.rehacer());
            case 21 -> procesarBatch();
            case 22 -> System.out.println("\nHasta pronto.");
            default -> System.out.println("\nOpcion invalida. Elija un numero entre 1 y 22.");
        }
    }

    // ---------------- ESTUDIANTES ----------------

    private void registrarEstudiante() {
        System.out.println("\n--- Registrar estudiante ---");
        String id = Consola.leerTexto("ID: ");
        String nombre = Consola.leerTexto("Nombre: ");
        String email = Consola.leerTexto("Email: ");
        int semestre = Consola.leerEntero("Semestre (1-" + Constantes.MAX_SEMESTRES + "): ");
        Facultad[] fs = sistema.getFacultades();
        for (int i = 0; i < fs.length; i++) {
            System.out.println("  " + (i + 1) + ". " + fs[i]);
        }
        int f = Consola.leerEntero("Facultad (1-5, 0 = ninguna): ");
        Estudiante e = sistema.registrarEstudiante(id, nombre, email, semestre, f - 1);
        System.out.println("\nEstudiante registrado correctamente.");
        e.mostrarInformacion();
    }

    private void buscarEstudiante() throws EstudianteNoEncontradoException {
        System.out.println("\n--- Buscar estudiante ---");
        Estudiante e = sistema.buscarEstudiante(Consola.leerTexto("ID: "));
        System.out.println();
        e.mostrarInformacion(true);
    }

    private void listarEstudiantes() {
        System.out.println("\n--- Estudiantes registrados ---");
        int n = 0;
        for (Estudiante e : sistema.listarEstudiantes()) {
            System.out.printf("%-10s %-22s sem %-2d %s%n", e.getId(), e.getNombre(),
                    e.getSemestre(), e.getEmail());
            n++;
        }
        System.out.println(n == 0 ? "(no hay estudiantes)" : "Total: " + n);
    }

    private void eliminarEstudiante() throws EstudianteNoEncontradoException {
        System.out.println("\n--- Eliminar estudiante ---");
        String id = Consola.leerTexto("ID: ");
        Estudiante e = sistema.buscarEstudiante(id);
        String r = Consola.leerTexto("Eliminar a " + e.getNombre() + "? (s/n): ");
        if (r.equalsIgnoreCase("s")) {
            sistema.eliminarEstudiante(id);
            System.out.println("Estudiante eliminado. (Puede recuperarlo con la opcion 19: Deshacer)");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    // ---------------- MATERIAS ----------------

    private void mostrarMaterias() {
        System.out.println("Materias existentes:");
        boolean alguna = false;
        for (Materia m : sistema.listarMaterias()) {
            System.out.println("  " + m);
            alguna = true;
        }
        if (!alguna) {
            System.out.println("  (no hay materias, cree una con la opcion 5)");
        }
    }

    private void crearMateria() {
        System.out.println("\n--- Crear materia ---");
        String codigo = Consola.leerTexto("Codigo (ej: CALC101): ");
        String nombre = Consola.leerTexto("Nombre: ");
        int cupos = Consola.leerEntero("Cupos maximos: ");
        int creditos = Consola.leerEntero("Creditos: ");
        Materia m = sistema.crearMateria(codigo, nombre, cupos, creditos);
        System.out.println("\nMateria creada: " + m);
    }

    private void agregarPrerequisito() {
        System.out.println("\n--- Agregar pre-requisito ---");
        mostrarMaterias();
        String cod = Consola.leerTexto("Codigo de la materia: ");
        String pre = Consola.leerTexto("Codigo del pre-requisito: ");
        sistema.agregarPrerequisito(cod, pre);
        System.out.println("\nPre-requisito agregado: " + pre.toUpperCase() + " es requisito de "
                + cod.toUpperCase());
    }

    private void mostrarPrerequisitos() {
        System.out.println("\n--- Pre-requisitos ---");
        mostrarMaterias();
        Materia m = sistema.buscarMateria(Consola.leerTexto("Codigo de la materia: "));
        ListaEnlazada<String> pre = m.getPrerequisitos();
        if (pre.estaVacia()) {
            System.out.println(m.getCodigo() + " no tiene pre-requisitos.");
        } else {
            System.out.println("Pre-requisitos de " + m.getCodigo() + " (" + pre.tamanio() + "):");
            for (String p : pre) {
                System.out.println("  - " + p);
            }
        }
    }

    // ---------------- INSCRIPCIONES ----------------

    private void inscribir() throws EstudianteNoEncontradoException, PreRequisitoNoAprobadoException {
        System.out.println("\n--- Inscribir estudiante ---");
        mostrarMaterias();
        String id = Consola.leerTexto("ID del estudiante: ");
        String cod = Consola.leerTexto("Codigo de la materia: ");
        Estudiante e = sistema.buscarEstudiante(id);
        Materia m = sistema.buscarMateria(cod);
        boolean inscrito = sistema.inscribir(id, cod);
        if (inscrito) {
            System.out.println("\n" + e.getNombre() + " inscrito en " + m.getCodigo()
                    + " (cupos restantes: " + m.cuposDisponibles() + ")");
        } else {
            System.out.println("\nLa materia " + m.getCodigo() + " esta llena. " + e.getNombre()
                    + " fue agregado a la COLA DE ESPERA (posicion "
                    + m.getColaEspera().tamanio() + ").");
        }
    }

    private void cancelarInscripcion() throws EstudianteNoEncontradoException {
        System.out.println("\n--- Cancelar inscripcion ---");
        mostrarMaterias();
        String id = Consola.leerTexto("ID del estudiante: ");
        String cod = Consola.leerTexto("Codigo de la materia: ");
        Estudiante promovido = sistema.cancelarInscripcion(id, cod);
        System.out.println("\nCancelacion exitosa.");
        if (promovido != null) {
            System.out.println("Cupo liberado y asignado a " + promovido.getNombre()
                    + " (primero en la cola de espera).");
        } else {
            System.out.println("Cupo liberado (nadie estaba en la cola de espera).");
        }
    }

    private void mostrarCola() throws ColaDeEsperaVaciaException {
        System.out.println("\n--- Cola de espera ---");
        mostrarMaterias();
        String cod = Consola.leerTexto("Codigo de la materia: ");
        System.out.println("\nCola de espera de " + cod.toUpperCase() + ":");
        System.out.println(sistema.mostrarColaEspera(cod));
    }

    // ---------------- AULAS Y CAMPUS ----------------

    private void mostrarAulas() {
        System.out.println("Aulas:");
        for (Aula a : sistema.getAulas()) {
            System.out.println("  " + a);
        }
    }

    private int pedirDia() {
        System.out.println("Dias: 0=Domingo 1=Lunes 2=Martes 3=Miercoles 4=Jueves 5=Viernes 6=Sabado");
        return Consola.leerEntero("Dia (0-6): ");
    }

    private void reservarHorario() throws HorarioConflictivoException {
        System.out.println("\n--- Reservar / cambiar horario ---");
        mostrarAulas();
        String aula = Consola.leerTexto("Aula: ");
        int dia = pedirDia();
        int hora = Consola.leerEntero("Hora de inicio (0-23): ");
        int duracion = Consola.leerEntero("Duracion en horas: ");
        String materia = Consola.leerTexto("Materia a la que se asigna (ENTER = ninguna): ");

        Aula a = sistema.buscarAula(aula);
        a.validar(dia, hora, duracion);
        System.out.println("\nVerificando disponibilidad...");
        for (int h = hora; h < hora + duracion; h++) {
            System.out.println("  " + Constantes.DIAS[dia] + " " + h + ":00 -> "
                    + (a.consultarDisponibilidad(dia, h) ? "LIBRE" : "OCUPADO"));
        }
        System.out.println(sistema.reservarHorario(aula, dia, hora, duracion, materia));
    }

    private void liberarHorario() throws HorarioConflictivoException {
        System.out.println("\n--- Liberar horario ---");
        mostrarAulas();
        String aula = Consola.leerTexto("Aula: ");
        int dia = pedirDia();
        int hora = Consola.leerEntero("Hora de inicio (0-23): ");
        int duracion = Consola.leerEntero("Duracion en horas: ");
        sistema.liberarHorario(aula, dia, hora, duracion);
        System.out.println("\nHorario liberado.");
    }

    private void consultarDisponibilidad() {
        System.out.println("\n--- Consultar disponibilidad ---");
        mostrarAulas();
        Aula a = sistema.buscarAula(Consola.leerTexto("Aula: "));
        int dia = pedirDia();
        int hora = Consola.leerEntero("Hora (0-23): ");
        System.out.println("\nAula " + a.getNombre() + ", " + Constantes.DIAS[dia] + " " + hora
                + ":00 -> " + (a.consultarDisponibilidad(dia, hora) ? "LIBRE" : "OCUPADO"));
        System.out.println("Horas ocupadas ese dia: " + a.resumenDia(dia));
    }

    // Devuelve el indice del edificio; si no existe ofrece crearlo
    private int resolverEdificio(String entrada) {
        MapaCampus c = sistema.getCampus();
        int i = c.indiceDe(entrada);
        if (i != -1) {
            return i;
        }
        String r = Consola.leerTexto("El edificio '" + entrada + "' no existe. Crearlo? (s/n): ");
        if (!r.equalsIgnoreCase("s")) {
            throw new IllegalArgumentException("Operacion cancelada: edificio inexistente");
        }
        return c.agregarEdificio(entrada);
    }

    private void agregarConexion() {
        System.out.println("\n--- Agregar conexion entre edificios ---");
        System.out.print(sistema.getCampus().listarEdificios());
        int a = resolverEdificio(Consola.leerTexto("Edificio A (nombre o numero): "));
        int b = resolverEdificio(Consola.leerTexto("Edificio B (nombre o numero): "));
        int metros = Consola.leerEntero("Distancia en metros: ");
        sistema.getCampus().conectar(a, b, metros);
        System.out.println("\nConexion creada: " + sistema.getCampus().getNombre(a) + " <-> "
                + sistema.getCampus().getNombre(b) + " (" + metros + "m)");
    }

    private void calcularRuta() {
        System.out.println("\n--- Ruta mas corta (Dijkstra) ---");
        MapaCampus c = sistema.getCampus();
        System.out.print(c.listarEdificios());
        int o = c.indiceDe(Consola.leerTexto("Origen (nombre o numero): "));
        int d = c.indiceDe(Consola.leerTexto("Destino (nombre o numero): "));
        if (o == -1 || d == -1) {
            throw new IllegalArgumentException("Origen o destino no existen en el campus");
        }
        System.out.println("\nRuta mas corta:");
        System.out.println(c.describir(c.rutaMasCorta(o, d)));
    }

    // ---------------- NOTAS Y REPORTES ----------------

    private void registrarNota() throws EstudianteNoEncontradoException {
        System.out.println("\n--- Registrar nota ---");
        mostrarMaterias();
        String id = Consola.leerTexto("ID del estudiante: ");
        int sem = Consola.leerEntero("Semestre (1-" + Constantes.MAX_SEMESTRES + "): ");
        String cod = Consola.leerTexto("Codigo de la materia: ");
        double nota = Consola.leerDecimal("Nota (0.0 - 5.0): ");
        sistema.registrarNota(id, sem, cod, nota);
        System.out.println(String.format(Locale.US, "\nNota %.1f registrada en %s (semestre %d).",
                nota, cod.toUpperCase(), sem));
    }

    private void verReporte() throws EstudianteNoEncontradoException {
        System.out.println("\n--- Reporte academico ---");
        String id = Consola.leerTexto("ID del estudiante: ");
        System.out.println();
        System.out.print(sistema.verReporte(id));
    }

    private void navegarReportes() {
        System.out.println("\n--- Navegador de reportes ---");
        NavegadorReportes nav = sistema.getNavegador();
        if (nav.getActual() == null) {
            System.out.println("Aun no ha visto ningun reporte (use la opcion 17).");
            return;
        }
        int op;
        do {
            System.out.println("\n" + nav.getActual());
            System.out.println("[Atras: " + nav.cuantosAtras() + " | Adelante: "
                    + nav.cuantosAdelante() + "]");
            op = Consola.leerEntero("1 = Atras, 2 = Adelante, 0 = Volver al menu: ");
            try {
                if (op == 1) {
                    nav.retroceder();
                } else if (op == 2) {
                    nav.avanzar();
                }
            } catch (IllegalStateException e) {
                System.out.println("\n" + e.getMessage());
            }
        } while (op != 0);
    }

    // ---------------- BATCH ----------------

    private void procesarBatch() throws ArchivoInvalidoException {
        System.out.println("\n--- Procesar inscripciones desde CSV ---");
        String ruta = Consola.leerTexto("Ruta del archivo (ENTER = inscripciones.csv): ");
        if (ruta.isEmpty()) {
            ruta = "inscripciones.csv";
        }
        SistemaAcademico.ResumenBatch r = sistema.procesarArchivoCSV(ruta);
        System.out.println("\n=== RESUMEN ===");
        System.out.println("Total de solicitudes: " + r.total());
        System.out.println("Inscritas directamente: " + r.inscritas());
        System.out.println("En cola de espera: " + r.enCola());
        System.out.println("Fallidas: " + r.fallidas());
    }
}