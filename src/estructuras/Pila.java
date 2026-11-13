package estructuras;

import java.util.NoSuchElementException;

// Pila (LIFO): el ultimo en entrar es el primero en salir
public class Pila<T> {

    private class Nodo {
        T dato;
        Nodo abajo;   // el nodo que esta debajo

        Nodo(T dato, Nodo abajo) {
            this.dato = dato;
            this.abajo = abajo;
        }
    }

    private Nodo tope;
    private int tamanio;

    // push
    public void apilar(T dato) {
        tope = new Nodo(dato, tope);
        tamanio++;
    }

    // pop
    public T desapilar() {
        if (tope == null) {
            throw new NoSuchElementException("La pila esta vacia");
        }
        T dato = tope.dato;
        tope = tope.abajo;
        tamanio--;
        return dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public void vaciar() {
        tope = null;
        tamanio = 0;
    }
}