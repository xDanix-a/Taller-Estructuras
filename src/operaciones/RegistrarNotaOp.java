package operaciones;

import java.util.Locale;

import modelo.Estudiante;

// Registrar una nota. Guarda la nota previa (o null si no existia) para poder revertir
public class RegistrarNotaOp extends Operacion {

    private final Estudiante estudiante;
    private final int semestre;
    private final String codigoMateria;
    private final double nota;
    private Double notaPrevia;

    public RegistrarNotaOp(Estudiante estudiante, int semestre, String codigoMateria, double nota) {
        this.estudiante = estudiante;
        this.semestre = semestre;
        this.codigoMateria = codigoMateria;
        this.nota = nota;
    }

    public void ejecutar() {
        notaPrevia = estudiante.getNota(semestre, codigoMateria);   // guardo como estaba
        estudiante.registrarNota(semestre, codigoMateria, nota);
    }

    @Override
    public String deshacer() {
        estudiante.restaurarNota(semestre, codigoMateria, notaPrevia);
        return "Se revirtio la nota de " + codigoMateria + " de " + estudiante.getNombre()
                + (notaPrevia == null ? " (se elimino)"
                        : String.format(Locale.US, " (vuelve a %.1f)", notaPrevia));
    }

    @Override
    public String rehacer() {
        ejecutar();
        return String.format(Locale.US, "Nota %.1f registrada en %s para %s", nota,
                codigoMateria, estudiante.getNombre());
    }
}