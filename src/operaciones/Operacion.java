package operaciones;

// Clase base: una operacion que se puede deshacer y rehacer.
// Cada hija guarda el ESTADO ANTERIOR que necesita para revertir el cambio.
// Ambos metodos devuelven un texto que describe lo que se hizo.
public abstract class Operacion {

    public abstract String deshacer();

    public abstract String rehacer();
}