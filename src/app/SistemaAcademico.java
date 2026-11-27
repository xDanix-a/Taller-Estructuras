package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

import estructuras.Cola;
import excepciones.ArchivoInvalidoException;
import excepciones.ColaDeEsperaVaciaException;
import excepciones.EstudianteNoEncontradoException;
import excepciones.HorarioConflictivoException;
import excepciones.PilaDeshacerVaciaException;
import excepciones.PreRequisitoNoAprobadoException;
import modelo.Aula;
import modelo.Estudiante;
import modelo.Facultad;
import modelo.HorarioAsignado;
import modelo.MapaCampus;
import modelo.Materia;
import modelo.NavegadorReportes;
import modelo.SolicitudInscripcion;
import operaciones.CambiarHorarioOp;
import operaciones.CancelarOp;
import operaciones.EliminarEstudianteOp;
import operaciones.GestorOperaciones;
import operaciones.InscribirOp;
import operaciones.RegistrarNotaOp;

// Nucleo del sistema: guarda las estructuras y contiene la logica de negocio.
// No lee del teclado (eso lo hace Menu).
public class SistemaAcademico {

    // Resumen de un procesamiento batch
    public record ResumenBatch(int total, int inscritas, int enCola, int fallidas) {
    }

    private final HashMap<String, Estudiante> estudiantes = new HashMap<>();
    private final HashMap<String, Materia> materias = new HashMap<>();
    private final TreeMap<String, Aula> aulas = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Facultad[] facultades = new Facultad[5];
    private final MapaCampus campus = new MapaCampus();
    private final GestorOperaciones gestor = new GestorOperaciones();
    private final NavegadorReportes navegador = new NavegadorReportes();

    public SistemaAcademico() {
        facultades[0] = new Facultad("ING", "Ingenieria");
        facultades[1] = new Facultad("CIE", "Ciencias");
        facultades[2] = new Facultad("HUM", "Humanidades");
        facultades[3] = new Facultad("SAL", "Salud");
        facultades[4] = new Facultad("ECO", "Economia");

        aulas.put("101", new Aula("101", 40));
        aulas.put("102", new Aula("102", 35));
        aulas.put("201", new Aula("201", 30));
        aulas.put("LAB1", new Aula("LAB1", 25));
        aulas.put("AUDITORIO", new Aula("AUDITORIO", 120));

        // Campus inicial: 5 edificios. Ingenieria -> Rectoria = 330 m pasando por Cafeteria
        campus.agregarEdificio("Ingenieria");
        campus.agregarEdificio("Biblioteca");
        campus.agregarEdificio("Cafeteria");
        campus.agregarEdificio("Rectoria");
        campus.agregarEdificio("Laboratorios");
        campus.conectar(0, 1, 100);
        campus.conectar(0, 2, 150);
        campus.conectar(1, 2, 120);
        campus.conectar(2, 3, 180);
        campus.conectar(1, 3, 350);
        campus.conectar(0, 4, 200);
        campus.conectar(4, 3, 250);
    }

    public Facultad[] getFacultades() {
        return facultades;
    }

    public MapaCampus getCampus() {
        return campus;
    }

    public NavegadorReportes getNavegador() {
        return navegador;
    }

    public Collection<Aula> getAulas() {
        return aulas.values();
    }

    // ---------------- Estudiantes ----------------

    // indiceFacultad: 0..4, o -1 si no se asigna facultad
    public Estudiante registrarEstudiante(String id, String nombre, String email, int semestre,
                                          int indiceFacultad) {
        if (estudiantes.containsKey(id.trim())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el ID " + id);
        }
        Facultad f = (indiceFacultad >= 0 && indiceFacultad < facultades.length)
                ? facultades[indiceFacultad] : null;
        Estudiante e = new Estudiante(id, nombre, email, semestre, f);
        estudiantes.put(e.getId(), e);
        return e;
    }

    public Estudiante buscarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante e = estudiantes.get(id.trim());
        if (e == null) {
            throw new EstudianteNoEncontradoException("No existe un estudiante con el ID " + id);
        }
        return e;
    }

    // Se copian a un TreeMap solo para listarlos ordenados por ID
    public Collection<Estudiante> listarEstudiantes() {
        return new TreeMap<>(estudiantes).values();
    }

    public Estudiante eliminarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(id);
        EliminarEstudianteOp op = new EliminarEstudianteOp(estudiantes, materias.values(), e);
        op.ejecutar();
        gestor.registrar(op);
        return e;
    }

    // ---------------- Materias ----------------

    public Materia crearMateria(String codigo, String nombre, int cupos, int creditos) {
        Materia m = new Materia(codigo, nombre, cupos, creditos);
        if (materias.containsKey(m.getCodigo())) {
            throw new IllegalArgumentException("Ya existe la materia " + m.getCodigo());
        }
        materias.put(m.getCodigo(), m);
        return m;
    }

    public Materia buscarMateria(String codigo) {
        Materia m = materias.get(codigo.trim().toUpperCase());
        if (m == null) {
            throw new IllegalArgumentException("No existe la materia " + codigo.toUpperCase());
        }
        return m;
    }

    public Collection<Materia> listarMaterias() {
        return new TreeMap<>(materias).values();
    }

    public void agregarPrerequisito(String codigoMateria, String codigoPrerequisito) {
        Materia m = buscarMateria(codigoMateria);
        Materia pre = buscarMateria(codigoPrerequisito);   // el requisito tambien debe existir
        m.agregarPrerequisito(pre.getCodigo());
    }

    // ---------------- Inscripciones ----------------

    // Devuelve true si quedo inscrito, false si quedo en la cola de espera
    public boolean inscribir(String idEstudiante, String codigoMateria)
            throws EstudianteNoEncontradoException, PreRequisitoNoAprobadoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        Materia m = buscarMateria(codigoMateria);
        InscribirOp op = new InscribirOp(e, m);
        boolean inscrito = op.ejecutar();   // si lanza excepcion, no se registra
        gestor.registrar(op);
        return inscrito;
    }

    // Devuelve el estudiante que recibio el cupo liberado, o null si nadie esperaba
    public Estudiante cancelarInscripcion(String idEstudiante, String codigoMateria)
            throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        Materia m = buscarMateria(codigoMateria);
        CancelarOp op = new CancelarOp(e, m);
        Estudiante promovido = op.ejecutar();
        gestor.registrar(op);
        return promovido;
    }

    public String mostrarColaEspera(String codigoMateria) throws ColaDeEsperaVaciaException {
        return buscarMateria(codigoMateria).mostrarColaEspera();
    }

    // ---------------- Aulas y horarios ----------------

    public Aula buscarAula(String nombre) {
        Aula a = aulas.get(nombre.trim());
        if (a == null) {
            throw new IllegalArgumentException("No existe el aula " + nombre);
        }
        return a;
    }

    // Reserva una franja. Si se indica una materia, queda asignada a ella
    // (y si ya tenia horario, es un CAMBIO: se libera el anterior y se reserva el nuevo)
    public String reservarHorario(String nombreAula, int dia, int hora, int duracion,
                                  String codigoMateria) throws HorarioConflictivoException {
        Aula aula = buscarAula(nombreAula);
        aula.validar(dia, hora, duracion);   // validar ANTES de tocar nada
        Materia m = (codigoMateria == null || codigoMateria.isBlank())
                ? null : buscarMateria(codigoMateria);
        HorarioAsignado antes = (m == null) ? null : m.getHorario();
        HorarioAsignado despues = new HorarioAsignado(aula, dia, hora, duracion);
        CambiarHorarioOp op = new CambiarHorarioOp(m, antes, despues);
        op.ejecutar();
        gestor.registrar(op);
        return antes == null ? "Reserva exitosa: " + despues
                : "Horario cambiado: " + antes + "  ->  " + despues;
    }

    public void liberarHorario(String nombreAula, int dia, int hora, int duracion)
            throws HorarioConflictivoException {
        Aula aula = buscarAula(nombreAula);
        aula.validar(dia, hora, duracion);
        Materia duena = null;   // materia que tenia exactamente esa franja (si hay)
        for (Materia m : materias.values()) {
            if (m.getHorario() != null && m.getHorario().coincideCon(aula, dia, hora, duracion)) {
                duena = m;
            }
        }
        HorarioAsignado antes = (duena != null) ? duena.getHorario()
                : new HorarioAsignado(aula, dia, hora, duracion);
        CambiarHorarioOp op = new CambiarHorarioOp(duena, antes, null);
        op.ejecutar();
        gestor.registrar(op);
    }

    // ---------------- Notas y reportes ----------------

    public void registrarNota(String idEstudiante, int semestre, String codigoMateria, double nota)
            throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        Materia m = buscarMateria(codigoMateria);
        RegistrarNotaOp op = new RegistrarNotaOp(e, semestre, m.getCodigo(), nota);
        op.ejecutar();
        gestor.registrar(op);
    }

    // Genera el reporte y lo registra en el navegador (atras / adelante)
    public String verReporte(String idEstudiante) throws EstudianteNoEncontradoException {
        String reporte = buscarEstudiante(idEstudiante).generarReporte();
        navegador.mostrar(reporte);
        return reporte;
    }

    // ---------------- Deshacer / rehacer ----------------

    public String deshacer() throws PilaDeshacerVaciaException {
        return gestor.deshacer();
    }

    public String rehacer() throws PilaDeshacerVaciaException {
        return gestor.rehacer();
    }

    // ---------------- Procesamiento batch (CSV -> cola -> inscripciones) ----------------

    // Formato: idEstudiante,codigoMateria (una solicitud por linea).
    // Se permite encabezado, lineas vacias y comentarios con #.
    // Se valida TODO el archivo antes de procesar nada.
    private Cola<SolicitudInscripcion> cargarSolicitudes(String ruta)
            throws ArchivoInvalidoException {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(Path.of(ruta));
        } catch (IOException | RuntimeException e) {
            throw new ArchivoInvalidoException("No se pudo leer el archivo '" + ruta + "' ("
                    + e.getClass().getSimpleName() + ")");
        }
        Cola<SolicitudInscripcion> cola = new Cola<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty() || linea.startsWith("#")) {
                continue;
            }
            String[] partes = linea.split(",");
            if (partes.length != 2 || partes[0].isBlank() || partes[1].isBlank()) {
                throw new ArchivoInvalidoException("Linea " + (i + 1) + " mal formada: '" + linea
                        + "' (se esperaba idEstudiante,codigoMateria)");
            }
            if (i == 0 && partes[0].trim().equalsIgnoreCase("idEstudiante")) {
                continue;   // es el encabezado
            }
            cola.encolar(new SolicitudInscripcion(partes[0].trim(), partes[1].trim(), i + 1));
        }
        if (cola.estaVacia()) {
            throw new ArchivoInvalidoException("El archivo no contiene solicitudes de inscripcion");
        }
        return cola;
    }

    public ResumenBatch procesarArchivoCSV(String ruta) throws ArchivoInvalidoException {
        Cola<SolicitudInscripcion> cola = cargarSolicitudes(ruta);
        int total = cola.tamanio();
        int inscritas = 0;
        int enCola = 0;
        int fallidas = 0;
        int numero = 0;
        System.out.println("Procesando " + total + " solicitudes...");
        while (!cola.estaVacia()) {
            SolicitudInscripcion s = cola.desencolar();   // FIFO: en orden de llegada
            numero++;
            String prefijo = "[" + numero + "/" + total + "] " + s.idEstudiante() + " -> "
                    + s.codigoMateria().toUpperCase() + ": ";
            try {
                if (inscribir(s.idEstudiante(), s.codigoMateria())) {
                    inscritas++;
                    System.out.println(prefijo + "INSCRITO");
                } else {
                    enCola++;
                    System.out.println(prefijo + "MATERIA LLENA -> en cola de espera");
                }
            } catch (EstudianteNoEncontradoException | PreRequisitoNoAprobadoException
                     | IllegalArgumentException | IllegalStateException e) {
                fallidas++;
                System.out.println(prefijo + "FALLIDA (" + e.getMessage() + ")");
            }
        }
        return new ResumenBatch(total, inscritas, enCola, fallidas);
    }

    // ---------------- Datos de ejemplo para probar rapido ----------------

    public void cargarDatosDemo() {
        crearMateria("CALC101", "Calculo I", 30, 4);
        crearMateria("CALC102", "Calculo II", 30, 4);
        crearMateria("FIS101", "Fisica I", 30, 4);
        crearMateria("FIS102", "Fisica II", 30, 4);
        crearMateria("PROG101", "Programacion I", 30, 4);
        crearMateria("MATDIS", "Matematicas Discretas", 30, 3);
        crearMateria("ESTD201", "Estructuras de Datos", 2, 4);   // solo 2 cupos: para ver la cola
        agregarPrerequisito("CALC102", "CALC101");
        agregarPrerequisito("FIS102", "FIS101");
        agregarPrerequisito("ESTD201", "PROG101");

        Estudiante ana = registrarEstudiante("2024001", "Ana Maria Gomez", "ana@uni.edu.co", 3, 0);
        registrarEstudiante("2024002", "Carlos Perez", "carlos@uni.edu.co", 1, 0);   // sin notas
        Estudiante laura = registrarEstudiante("2024003", "Laura Diaz", "laura@uni.edu.co", 2, 0);
        Estudiante pedro = registrarEstudiante("2024004", "Pedro Ruiz", "pedro@uni.edu.co", 2, 1);
        Estudiante sofia = registrarEstudiante("2024005", "Sofia Mora", "sofia@uni.edu.co", 2, 4);

        ana.registrarNota(1, "CALC101", 4.5);
        ana.registrarNota(1, "FIS101", 2.8);   // reprobada: Ana NO puede ver FIS102
        ana.registrarNota(1, "PROG101", 5.0);
        ana.registrarNota(2, "MATDIS", 3.5);
        laura.registrarNota(1, "PROG101", 4.0);
        pedro.registrarNota(1, "PROG101", 3.2);
        sofia.registrarNota(1, "PROG101", 3.0);
    }
}