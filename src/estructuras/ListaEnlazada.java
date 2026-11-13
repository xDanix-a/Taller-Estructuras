package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ListaEnlazada<T> implements Iterable<T> {

    // Cada nodo guarda un dato y apunta al siguiente
    private class Nodo {
        T dato;
        Nodo siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo cabeza;   // primer nodo
    private Nodo cola;     // ultimo nodo (para agregar al final rapido)
    private int tamanio;

    // Agrega al final: O(1)
    public void agregar(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            cola.siguiente = nuevo;
        }
        cola = nuevo;
        tamanio++;
    }

    // Busca con equals: O(n)
    public boolean contiene(T dato) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    // Elimina la primera aparicion. Devuelve true si lo encontro
    public boolean eliminar(T dato) {
        Nodo anterior = null;
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                if (anterior == null) {
                    cabeza = actual.siguiente;           // era la cabeza
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                if (actual == cola) {
                    cola = anterior;                     // era el ultimo
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    public void limpiar() {
        cabeza = null;
        cola = null;
        tamanio = 0;
    }

    // Permite usar for (T x : lista)
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo actual = cabeza;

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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (T t : this) {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(t);
        }
        return sb.append("]").toString();
    }
}