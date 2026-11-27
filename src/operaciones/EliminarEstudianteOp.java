package operaciones;

import java.util.Collection;
import java.util.Map;

import estructuras.ListaEnlazada;
import modelo.Estudiante;
import modelo.Materia;

// Eliminar un estudiante. Se cancelan sus inscripciones (con CancelarOp, asi los cupos
// liberados pasan a quienes esperan) y se retira de las colas de espera.
// Al deshacer, vuelve a las colas al FINAL (no se conserva la posicion exacta).
public class EliminarEstudianteOp extends Operacion {

    private final Map<String, Estudiante> mapa;
    private final Collection<Materia> materias;
    private final Estudiante estudiante;
    private final ListaEnlazada<CancelarOp> cancelaciones = new ListaEnlazada<>();
    private final ListaEnlazada<Materia> colasDondeEstaba = new ListaEnlazada<>();

    public EliminarEstudianteOp(Map<String, Estudiante> mapa, Collection<Materia> materias,
                                Estudiante estudiante) {
        this.mapa = mapa;
        this.materias = materias;
        this.estudiante = estudiante;
    }

    public void ejecutar() {
        cancelaciones.limpiar();
        colasDondeEstaba.limpiar();
        for (Materia m : materias) {
            if (m.estaInscrito(estudiante)) {
                CancelarOp op = new CancelarOp(estudiante, m);
                op.ejecutar();
                cancelaciones.agregar(op);
            } else if (m.quitarDeCola(estudiante)) {
                colasDondeEstaba.agregar(m);
            }
        }
        mapa.remove(estudiante.getId());
    }

    @Override
    public String deshacer() {
        mapa.put(estudiante.getId(), estudiante);
        for (CancelarOp op : cancelaciones) {
            op.deshacer();
        }
        for (Materia m : colasDondeEstaba) {
            m.getColaEspera().encolar(estudiante);
        }
        return "Estudiante " + estudiante.getNombre() + " restaurado (con sus inscripciones)";
    }

    @Override
    public String rehacer() {
        ejecutar();
        return "Estudiante " + estudiante.getNombre() + " eliminado de nuevo";
    }
}