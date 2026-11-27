package operaciones;

import modelo.Estudiante;
import modelo.Materia;

// Cancelar inscripcion. Guarda quien fue promovido desde la cola para poder revertirlo
public class CancelarOp extends Operacion {

    private final Estudiante estudiante;
    private final Materia materia;
    private Estudiante promovido;   // null si nadie esperaba

    public CancelarOp(Estudiante estudiante, Materia materia) {
        this.estudiante = estudiante;
        this.materia = materia;
    }

    // Devuelve el estudiante que recibio el cupo liberado, o null
    public Estudiante ejecutar() {
        promovido = materia.cancelar(estudiante);
        return promovido;
    }

    @Override
    public String deshacer() {
        if (promovido != null) {
            materia.revertirPromocion(promovido);   // vuelve al frente de la cola
        }
        materia.restaurarInscripcion(estudiante);
        return "Se restauro la inscripcion de " + estudiante.getNombre() + " en "
                + materia.getCodigo();
    }

    @Override
    public String rehacer() {
        ejecutar();
        return estudiante.getNombre() + " cancelo su inscripcion en " + materia.getCodigo();
    }
}