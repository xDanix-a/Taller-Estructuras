package modelo;

import java.util.Locale;
import java.util.Objects;

import util.Constantes;

// Una entrada del historial: que materia, en que semestre y con que nota
public class RegistroAcademico {

    private final String codigoMateria;
    private final int semestre;
    private final double nota;

    public RegistroAcademico(String codigoMateria, int semestre, double nota) {
        this.codigoMateria = codigoMateria;
        this.semestre = semestre;
        this.nota = nota;
    }

    public String getCodigoMateria() {
        return codigoMateria;
    }

    public int getSemestre() {
        return semestre;
    }

    public double getNota() {
        return nota;
    }

    public boolean estaAprobada() {
        return nota >= Constantes.NOTA_APROBATORIA;
    }

    // Dos registros son iguales si tienen el mismo codigo y semestre
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof RegistroAcademico)) {
            return false;
        }
        RegistroAcademico r = (RegistroAcademico) o;
        return semestre == r.semestre && codigoMateria.equals(r.codigoMateria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoMateria, semestre);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Sem %d - %s: %.1f", semestre, codigoMateria, nota);
    }
}