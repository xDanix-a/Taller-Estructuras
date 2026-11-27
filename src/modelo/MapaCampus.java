package modelo;

import java.util.Arrays;

import estructuras.Pila;

public class MapaCampus {

    public static final int MAX_EDIFICIOS = 10;
    private static final int INFINITO = Integer.MAX_VALUE;

    private final String[] nombres = new String[MAX_EDIFICIOS];
    // Matriz de adyacencia: distancias[i][j] = metros entre i y j (0 = sin camino directo)
    private final int[][] distancias = new int[MAX_EDIFICIOS][MAX_EDIFICIOS];
    private int total;   // cuantos edificios hay registrados

    // Resultado de buscar una ruta
    public record Ruta(boolean existe, int distanciaTotal, int[] camino) {
    }

    public int getTotalEdificios() {
        return total;
    }

    // Agrega un edificio y devuelve su indice
    public int agregarEdificio(String nombre) {
        if (total >= MAX_EDIFICIOS) {
            throw new IllegalStateException("El campus ya tiene el maximo de " + MAX_EDIFICIOS + " edificios");
        }
        if (indiceDe(nombre) != -1) {
            throw new IllegalArgumentException("Ya existe el edificio " + nombre);
        }
        nombres[total] = nombre.trim();
        return total++;
    }

    // Busca por nombre (sin importar mayusculas) o por numero (1..total). -1 si no existe
    public int indiceDe(String entrada) {
        String e = entrada.trim();
        for (int i = 0; i < total; i++) {
            if (nombres[i].equalsIgnoreCase(e)) {
                return i;
            }
        }
        try {
            int n = Integer.parseInt(e);
            if (n >= 1 && n <= total) {
                return n - 1;
            }
        } catch (NumberFormatException ignorada) {
            // no era un numero: el edificio no existe
        }
        return -1;
    }

    public String getNombre(int indice) {
        return nombres[indice];
    }

    // Conecta dos edificios en AMBOS sentidos (grafo no dirigido)
    public void conectar(int a, int b, int metros) {
        if (a == b) {
            throw new IllegalArgumentException("No se puede conectar un edificio consigo mismo");
        }
        if (metros <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor que 0");
        }
        distancias[a][b] = metros;
        distancias[b][a] = metros;
    }

    public String listarEdificios() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < total; i++) {
            sb.append("  ").append(i + 1).append(". ").append(nombres[i]).append("\n");
        }
        return sb.toString();
    }

    // Algoritmo de Dijkstra con arreglos: O(N^2)
    public Ruta rutaMasCorta(int origen, int destino) {
        int n = total;
        int[] dist = new int[n];
        int[] previo = new int[n];
        boolean[] visitado = new boolean[n];
        Arrays.fill(dist, INFINITO);
        Arrays.fill(previo, -1);
        dist[origen] = 0;

        for (int paso = 0; paso < n; paso++) {
            // 1) elegir el nodo NO visitado con menor distancia conocida
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!visitado[i] && dist[i] != INFINITO && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1) {
                break;   // lo que queda es inalcanzable
            }
            visitado[u] = true;

            // 2) probar si pasar por u acorta el camino a sus vecinos
            for (int v = 0; v < n; v++) {
                int peso = distancias[u][v];
                if (peso > 0 && !visitado[v] && dist[u] + peso < dist[v]) {
                    dist[v] = dist[u] + peso;
                    previo[v] = u;
                }
            }
        }

        if (dist[destino] == INFINITO) {
            return new Ruta(false, 0, new int[0]);
        }

        // Reconstruir el camino con una PILA: se apila de destino a origen y se desapila al reves
        Pila<Integer> pila = new Pila<>();
        for (int nodo = destino; nodo != -1; nodo = previo[nodo]) {
            pila.apilar(nodo);
        }
        int[] camino = new int[pila.tamanio()];
        for (int i = 0; !pila.estaVacia(); i++) {
            camino[i] = pila.desapilar();
        }
        return new Ruta(true, dist[destino], camino);
    }

    // Ejemplo: Ingenieria -> Cafeteria (150m) -> Rectoria (180m)
    public String describir(Ruta ruta) {
        if (!ruta.existe()) {
            return "No existe un camino entre esos edificios.";
        }
        int[] c = ruta.camino();
        StringBuilder sb = new StringBuilder(nombres[c[0]]);
        for (int i = 1; i < c.length; i++) {
            sb.append(" -> ").append(nombres[c[i]])
              .append(" (").append(distancias[c[i - 1]][c[i]]).append("m)");
        }
        sb.append("\nDistancia TOTAL: ").append(ruta.distanciaTotal()).append(" metros");
        return sb.toString();
    }
}