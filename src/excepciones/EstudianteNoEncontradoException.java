package excepciones;

public class EstudianteNoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    public EstudianteNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}