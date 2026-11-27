package modelo;

import estructuras.Pila;

// Navegacion tipo navegador web: una pila para "atras" y otra para "adelante"
public class NavegadorReportes {

    private final Pila<String> atras = new Pila<>();
    private final Pila<String> adelante = new Pila<>();
    private String actual;

    // Registra un reporte recien visto
    public void mostrar(String reporte) {
        if (actual != null) {
            atras.apilar(actual);
        }
        actual = reporte;
        adelante.vaciar();
    }

    public String retroceder() {
        if (atras.estaVacia()) {
            throw new IllegalStateException("No hay reportes anteriores");
        }
        adelante.apilar(actual);
        actual = atras.desapilar();
        return actual;
    }

    public String avanzar() {
        if (adelante.estaVacia()) {
            throw new IllegalStateException("No hay reportes siguientes");
        }
        atras.apilar(actual);
        actual = adelante.desapilar();
        return actual;
    }

    public String getActual() {
        return actual;
    }

    public int cuantosAtras() {
        return atras.tamanio();
    }

    public int cuantosAdelante() {
        return adelante.tamanio();
    }
}