package operaciones;

import estructuras.Pila;
import excepciones.PilaDeshacerVaciaException;

// Administra las dos pilas: deshacer y rehacer
public class GestorOperaciones {

    private final Pila<Operacion> pilaDeshacer = new Pila<>();
    private final Pila<Operacion> pilaRehacer = new Pila<>();

    // Al registrar una operacion NUEVA, la pila de rehacer se vacia
    public void registrar(Operacion op) {
        pilaDeshacer.apilar(op);
        pilaRehacer.vaciar();
    }

    public String deshacer() throws PilaDeshacerVaciaException {
        if (pilaDeshacer.estaVacia()) {
            throw new PilaDeshacerVaciaException("No hay operaciones para deshacer");
        }
        Operacion op = pilaDeshacer.desapilar();
        String mensaje;
        try {
            mensaje = op.deshacer();
        } catch (RuntimeException e) {
            pilaDeshacer.apilar(op);   // si falla, la operacion sigue pendiente
            throw e;
        }
        pilaRehacer.apilar(op);
        return mensaje;
    }

    public String rehacer() throws PilaDeshacerVaciaException {
        if (pilaRehacer.estaVacia()) {
            throw new PilaDeshacerVaciaException("No hay operaciones para rehacer");
        }
        Operacion op = pilaRehacer.desapilar();
        String mensaje;
        try {
            mensaje = op.rehacer();
        } catch (RuntimeException e) {
            pilaRehacer.apilar(op);
            throw e;
        }
        pilaDeshacer.apilar(op);
        return mensaje;
    }

    public int pendientesDeshacer() {
        return pilaDeshacer.tamanio();
    }

    public int pendientesRehacer() {
        return pilaRehacer.tamanio();
    }
}