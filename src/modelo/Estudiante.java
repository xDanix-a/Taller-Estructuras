package modelo;

import java.util.Locale;

import estructuras.ListaEnlazada;
import util.Constantes;

public class Estudiante extends Persona {

    private int semestre;
    private Facultad facultad;

    // Matriz de notas: 10 semestres x 20 materias. null = "sin nota"
    private final Double[][] notas =
            new Double[Constantes.MAX_SEMESTRES][Constantes.MAX_MATERIAS_SEMESTRE];
    // Matriz paralela: guarda el codigo de la materia de cada nota
    private final String[][] codigos =
            new String[Constantes.MAX_SEMESTRES][Constantes.MAX_MATERIAS_SEMESTRE];

    private final ListaEnlazada<RegistroAcademico> historialMaterias = new ListaEnlazada<>();

    public Estudiante(String id, String nombre, String email, int semestre, Facultad facultad) {
        super(id, nombre, email);
        if (semestre < 1 || semestre > Constantes.MAX_SEMESTRES) {
            throw new IllegalArgumentException(
                    "El semestre debe estar entre 1 y " + Constantes.MAX_SEMESTRES);
        }
        this.semestre = semestre;
        this.facultad = facultad;
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public Facultad getFacultad() {
        return facultad;
    }

    public ListaEnlazada<RegistroAcademico> getHistorialMaterias() {
        return historialMaterias;
    }

    @Override
    public String getRol() {
        return "Estudiante";
    }

    // ---------------- Notas (matriz) ----------------

    private void validarSemestre(int sem) {
        if (sem < 1 || sem > Constantes.MAX_SEMESTRES) {
            throw new IllegalArgumentException(
                    "El semestre debe estar entre 1 y " + Constantes.MAX_SEMESTRES);
        }
    }

    // Busca en que columna de la fila esta la materia. -1 si no esta
    private int buscarColumna(int fila, String codigo) {
        for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
            if (codigo.equals(codigos[fila][c])) {
                return c;
            }
        }
        return -1;
    }

    private int primeraColumnaLibre(int fila) {
        for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
            if (codigos[fila][c] == null) {
                return c;
            }
        }
        return -1;
    }

    // Registra la nota de una materia. Si ya habia nota, la reemplaza
    public void registrarNota(int sem, String codigoMateria, double nota) {
        validarSemestre(sem);
        if (nota < Constantes.NOTA_MINIMA || nota > Constantes.NOTA_MAXIMA) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0");
        }
        int fila = sem - 1;
        int col = buscarColumna(fila, codigoMateria);
        if (col == -1) {
            col = primeraColumnaLibre(fila);
            if (col == -1) {
                throw new IllegalStateException("El semestre " + sem + " ya tiene "
                        + Constantes.MAX_MATERIAS_SEMESTRE + " materias (maximo permitido)");
            }
            codigos[fila][col] = codigoMateria;
        } else {
            historialMaterias.eliminar(new RegistroAcademico(codigoMateria, sem, 0));
        }
        notas[fila][col] = nota;
        historialMaterias.agregar(new RegistroAcademico(codigoMateria, sem, nota));
    }

    // Devuelve la nota o null si no hay
    public Double getNota(int sem, String codigoMateria) {
        validarSemestre(sem);
        int col = buscarColumna(sem - 1, codigoMateria);
        return col == -1 ? null : notas[sem - 1][col];
    }

    // Lo usa DESHACER. Si 'previa' es null, la nota no existia: se borra
    public void restaurarNota(int sem, String codigoMateria, Double previa) {
        validarSemestre(sem);
        int fila = sem - 1;
        int col = buscarColumna(fila, codigoMateria);
        if (col == -1) {
            return;
        }
        historialMaterias.eliminar(new RegistroAcademico(codigoMateria, sem, 0));
        if (previa == null) {
            notas[fila][col] = null;
            codigos[fila][col] = null;
        } else {
            notas[fila][col] = previa;
            historialMaterias.agregar(new RegistroAcademico(codigoMateria, sem, previa));
        }
    }

    private int contarNotas(int fila) {
        int n = 0;
        for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
            if (notas[fila][c] != null) {
                n++;
            }
        }
        return n;
    }

    public boolean tieneNotas() {
        for (int f = 0; f < Constantes.MAX_SEMESTRES; f++) {
            if (contarNotas(f) > 0) {
                return true;
            }
        }
        return false;
    }

    public double promedioSemestre(int sem) {
        validarSemestre(sem);
        double suma = 0;
        int n = 0;
        for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
            if (notas[sem - 1][c] != null) {
                suma += notas[sem - 1][c];
                n++;
            }
        }
        return n == 0 ? 0.0 : suma / n;
    }

    public double promedioAcumulado() {
        double suma = 0;
        int n = 0;
        for (int f = 0; f < Constantes.MAX_SEMESTRES; f++) {
            for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
                if (notas[f][c] != null) {
                    suma += notas[f][c];
                    n++;
                }
            }
        }
        return n == 0 ? 0.0 : suma / n;
    }

    // ---------------- Historial (lista enlazada) ----------------

    // True si tiene la materia aprobada (nota >= 3.0) en algun semestre
    public boolean aprobo(String codigoMateria) {
        for (RegistroAcademico r : historialMaterias) {
            if (r.getCodigoMateria().equals(codigoMateria) && r.estaAprobada()) {
                return true;
            }
        }
        return false;
    }

    public int contarAprobadas() {
        int n = 0;
        for (RegistroAcademico r : historialMaterias) {
            if (r.estaAprobada()) {
                n++;
            }
        }
        return n;
    }

    public int contarReprobadas() {
        return historialMaterias.tamanio() - contarAprobadas();
    }

    // ---------------- Reporte ----------------

    public String generarReporte() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- REPORTE ACADEMICO ---\n");
        sb.append("Estudiante: ").append(getNombre()).append(" (ID: ").append(getId()).append(")\n");
        if (!tieneNotas()) {
            sb.append("\nSin notas registradas.\n");
            return sb.toString();
        }
        for (int f = 0; f < Constantes.MAX_SEMESTRES; f++) {
            if (contarNotas(f) == 0) {
                continue;
            }
            sb.append("\nSemestre ").append(f + 1).append(":\n");
            for (int c = 0; c < Constantes.MAX_MATERIAS_SEMESTRE; c++) {
                if (notas[f][c] != null) {
                    sb.append(String.format(Locale.US, "  %s: %.1f%n", codigos[f][c], notas[f][c]));
                }
            }
            sb.append(String.format(Locale.US, "  Promedio: %.2f%n", promedioSemestre(f + 1)));
        }
        sb.append("\n=== RESUMEN ===\n");
        sb.append(String.format(Locale.US, "Promedio acumulado: %.2f%n", promedioAcumulado()));
        sb.append("Materias aprobadas: ").append(contarAprobadas()).append("\n");
        sb.append("Materias reprobadas: ").append(contarReprobadas()).append("\n");
        sb.append(reporteReprobadas());
        return sb.toString();
    }

    public String reporteReprobadas() {
        StringBuilder sb = new StringBuilder();
        for (RegistroAcademico r : historialMaterias) {
            if (!r.estaAprobada()) {
                sb.append(String.format(Locale.US, "  - %s (semestre %d): %.1f%n",
                        r.getCodigoMateria(), r.getSemestre(), r.getNota()));
            }
        }
        return sb.length() == 0 ? "" : "Detalle de reprobadas:\n" + sb;
    }

    // ---------------- Polimorfismo ----------------

    // SOBRESCRITURA (override) del metodo de Persona
    @Override
    public void mostrarInformacion() {
        super.mostrarInformacion();
        System.out.println("Semestre: " + semestre);
        System.out.println("Facultad: " + (facultad == null ? "(sin asignar)" : facultad));
        if (tieneNotas()) {
            System.out.println(String.format(Locale.US, "Promedio acumulado: %.2f", promedioAcumulado()));
        } else {
            System.out.println("Promedio acumulado: 0.0 (sin notas aun)");
        }
    }

    // SOBRECARGA (overload): mismo nombre, distintos parametros
    public void mostrarInformacion(boolean detallado) {
        mostrarInformacion();
        if (detallado) {
            System.out.println("Historial de materias: " + historialMaterias);
        }
    }
}