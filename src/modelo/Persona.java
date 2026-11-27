package modelo;

import java.util.Objects;

// Clase ABSTRACTA: no se puede hacer "new Persona(...)", solo sirve de base
public abstract class Persona {

    private final String id;
    private String nombre;
    private String email;

    protected Persona(String id, String nombre, String email) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El ID no puede estar vacio");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("El email no es valido (debe contener @)");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.email = email.trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Metodo abstracto: cada hija esta OBLIGADA a implementarlo
    public abstract String getRol();

    // Las hijas lo sobrescriben y agregan sus propios datos
    public void mostrarInformacion() {
        System.out.println("ID: " + id);
        System.out.println("Nombre: " + nombre);
        System.out.println("Email: " + email);
    }

    // Dos personas son iguales si tienen el mismo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Persona)) {
            return false;
        }
        return id.equals(((Persona) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + id + ")";
    }
}