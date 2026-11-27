package operaciones;

import excepciones.PreRequisitoNoAprobadoException;
import modelo.Estudiante;
import modelo.Materia;

// Inscribir a un estudiante (queda inscrito o en cola de espera)
public class InscribirOp extends Operacion {

    private final Estudiante estudiante;
    private final Materia materia;
    private boolean quedoEnCola;

    public InscribirOp(Estudiante estudiante, Materia materia) {
        this.estudiante = estudiante;
        this.materia = materia;
    }

    // Devuelve true si quedo inscrito, false si quedo en cola de espera
    public boolean ejecutar() throws PreRequisitoNoAprobadoException {
        quedoEnCola = !materia.inscribirOEncolar(estudiante);
        return !quedoEnCola;
    }

    @Override
    public String deshacer() {
        if (quedoEnCola) {
            materia.quitarDeCola(estudiante);
            return estudiante.getNombre() + " fue removido de la cola de espera de "
                    + materia.getCodigo();
        }
        materia.cancelar(estudiante);   // la cola estaba vacia, nadie es promovido
        return estudiante.getNombre() + " ya NO esta inscrito en " + materia.getCodigo();
    }

    @Override
    public String rehacer() {
        try {
            ejecutar();
        } catch (PreRequisitoNoAprobadoException e) {
            throw new IllegalStateException("No se pudo rehacer: " + e.getMessage());
        }
        return estudiante.getNombre() + (quedoEnCola ? " en cola de espera de " : " inscrito en ")
                + materia.getCodigo();
    }
}