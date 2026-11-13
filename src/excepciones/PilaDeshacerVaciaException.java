package excepciones;

public class PilaDeshacerVaciaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PilaDeshacerVaciaException(String mensaje) {
        super(mensaje);
    }
}