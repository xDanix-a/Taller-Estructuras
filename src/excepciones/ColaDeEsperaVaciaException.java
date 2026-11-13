package excepciones;

public class ColaDeEsperaVaciaException extends Exception {
    private static final long serialVersionUID = 1L;

    public ColaDeEsperaVaciaException(String mensaje) {
        super(mensaje);
    }
}