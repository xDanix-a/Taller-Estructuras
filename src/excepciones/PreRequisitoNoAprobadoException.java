package excepciones;

public class PreRequisitoNoAprobadoException extends Exception {
    private static final long serialVersionUID = 1L;

    public PreRequisitoNoAprobadoException(String mensaje) {
        super(mensaje);
    }
}