package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

// Cola (FIFO): el primero en entrar es el primero en salir
public class Cola<T> implements Iterable<T> {

    private class Nodo {
        T dato;
        Nodo siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo frente;   // el primero (el que sale)
    private Nodo fin;      // el ultimo (donde se agrega)
    private int tamanio;

    // enqueue: agrega al final
    public void encolar(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamanio++;
    }

    // Solo se usa al DESHACER una promocion: devuelve al estudiante al primer lugar
    public void insertarAlFrente(T dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.siguiente = frente;
        frente = nuevo;
        if (fin == null) {
            fin = nuevo;
        }
        tamanio++;
    }

    // dequeue: saca el primero
    public T desencolar() {
        if (frente == null) {
            throw new NoSuchElementException("La cola esta vacia");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    // Saca a alguien del medio de la cola (por ejemplo, si lo eliminan)
    public boolean eliminar(T dato) {
        Nodo anterior = null;
        Nodo actual = frente;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                if (anterior == null) {
                    frente = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                if (actual == fin) {
                    fin = anterior;
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public boolean contiene(T dato) {
        for (T t : this) {
            if (t.equals(dato)) {
                return true;
            }
        }
        return false;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamanio() {
        return tamanio;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo actual = frente;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }
}