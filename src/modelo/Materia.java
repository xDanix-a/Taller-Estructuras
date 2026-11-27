package modelo;

import estructuras.Cola;
import estructuras.ListaEnlazada;
import excepciones.ColaDeEsperaVaciaException;
import excepciones.CupoLlenoException;
import excepciones.PreRequisitoNoAprobadoException;

public class Materia {

    private final String codigo;
    private final String nombre;
    private final int cuposMaximos;
    private final int creditos;

    private final ListaEnlazada<String> prerequisitos = new ListaEnlazada<>();
    private final ListaEnlazada<Estudiante> inscritos = new ListaEnlazada<>();
    private final Cola<Estudiante> colaEspera = new Cola<>();
    private HorarioAsignado horario;   // null si todavia no tiene horario

    public Materia(String codigo, String nombre, int cuposMaximos, int creditos) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El codigo y el nombre no pueden estar vacios");
        }
        if (cuposMaximos < 1) {
            throw new IllegalArgumentException("Los cupos maximos deben ser al menos 1");
        }
        if (creditos < 1) {
            throw new IllegalArgumentException("Los creditos deben ser al menos 1");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.cuposMaximos = cuposMaximos;
        this.creditos = creditos;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCuposMaximos() {
        return cuposMaximos;
    }

    public int getCreditos() {
        return creditos;
    }

    public int cuposDisponibles() {
        return cuposMaximos - inscritos.tamanio();
    }

    public HorarioAsignado getHorario() {
        return horario;
    }

    public void setHorario(HorarioAsignado horario) {
        this.horario = horario;
    }

    public ListaEnlazada<String> getPrerequisitos() {
        return prerequisitos;
    }

    public ListaEnlazada<Estudiante> getInscritos() {
        return inscritos;
    }

    public Cola<Estudiante> getColaEspera() {
        return colaEspera;
    }

    public boolean estaInscrito(Estudiante e) {
        return inscritos.contiene(e);
    }

    public boolean estaEnCola(Estudiante e) {
        return colaEspera.contiene(e);
    }

    // ---------------- Pre-requisitos (lista enlazada) ----------------

    public void agregarPrerequisito(String codigoPrerequisito) {
        String cod = codigoPrerequisito.trim().toUpperCase();
        if (cod.equals(codigo)) {
            throw new IllegalArgumentException("Una materia no puede ser pre-requisito de si misma");
        }
        if (prerequisitos.contiene(cod)) {
            throw new IllegalArgumentException(cod + " ya es pre-requisito de " + codigo);
        }
        prerequisitos.agregar(cod);
    }

    // Verifica que el estudiante tenga aprobados TODOS los pre-requisitos
    public void verificarPrerequisitos(Estudiante e) throws PreRequisitoNoAprobadoException {
        StringBuilder faltantes = new StringBuilder();
        for (String pre : prerequisitos) {
            if (!e.aprobo(pre)) {
                if (faltantes.length() > 0) {
                    faltantes.append(", ");
                }
                faltantes.append(pre);
            }
        }
        if (faltantes.length() > 0) {
            throw new PreRequisitoNoAprobadoException(e.getNombre()
                    + " no ha aprobado los pre-requisitos de " + codigo + ": " + faltantes);
        }
    }

    // ---------------- Inscripcion y cola de espera ----------------

    // Inscribe si cumple los pre-requisitos y hay cupo. Si no hay cupo lanza CupoLlenoException
    public void inscribir(Estudiante e) throws CupoLlenoException, PreRequisitoNoAprobadoException {
        if (inscritos.contiene(e)) {
            throw new IllegalStateException(e.getNombre() + " ya esta inscrito en " + codigo);
        }
        if (colaEspera.contiene(e)) {
            throw new IllegalStateException(e.getNombre() + " ya esta en la cola de espera de " + codigo);
        }
        if (e.aprobo(codigo)) {
            throw new IllegalStateException(e.getNombre() + " ya aprobo " + codigo);
        }
        verificarPrerequisitos(e);
        if (inscritos.tamanio() >= cuposMaximos) {
            throw new CupoLlenoException("La materia " + codigo + " esta llena (" + cuposMaximos + " cupos)");
        }
        inscritos.agregar(e);
    }

    // Intenta inscribir; si esta llena, lo agrega a la cola de espera
    // Devuelve true si quedo inscrito, false si quedo en la cola
    public boolean inscribirOEncolar(Estudiante e) throws PreRequisitoNoAprobadoException {
        try {
            inscribir(e);
            return true;
        } catch (CupoLlenoException ex) {
            colaEspera.encolar(e);
            return false;
        }
    }

    // Cancela la inscripcion. Si alguien esperaba, el PRIMERO de la cola recibe el cupo
    // Devuelve el estudiante promovido, o null si nadie esperaba
    public Estudiante cancelar(Estudiante e) {
        if (!inscritos.eliminar(e)) {
            throw new IllegalStateException(e.getNombre() + " no esta inscrito en " + codigo);
        }
        if (!colaEspera.estaVacia()) {
            return moverPrimeroDeColaAInscritos();
        }
        return null;
    }

    private Estudiante moverPrimeroDeColaAInscritos() {
        Estudiante promovido = colaEspera.desencolar();
        inscritos.agregar(promovido);
        return promovido;
    }

    public Estudiante promoverSiguiente() throws ColaDeEsperaVaciaException {
        if (colaEspera.estaVacia()) {
            throw new ColaDeEsperaVaciaException("La cola de espera de " + codigo + " esta vacia");
        }
        return moverPrimeroDeColaAInscritos();
    }

    public boolean quitarDeCola(Estudiante e) {
        return colaEspera.eliminar(e);
    }

    // Lo usa DESHACER: inscribe sin validaciones (el estado anterior ya era valido)
    public void restaurarInscripcion(Estudiante e) {
        inscritos.agregar(e);
    }

    // Lo usa DESHACER: el promovido vuelve al FRENTE de la cola de espera
    public void revertirPromocion(Estudiante promovido) {
        inscritos.eliminar(promovido);
        colaEspera.insertarAlFrente(promovido);
    }

    public String mostrarColaEspera() throws ColaDeEsperaVaciaException {
        if (colaEspera.estaVacia()) {
            throw new ColaDeEsperaVaciaException("La cola de espera de " + codigo + " esta vacia");
        }
        StringBuilder sb = new StringBuilder();
        int pos = 1;
        for (Estudiante e : colaEspera) {
            sb.append("Posicion ").append(pos++).append(": ").append(e.getNombre()).append("\n");
        }
        sb.append("\nTotal en espera: ").append(colaEspera.tamanio());
        return sb.toString();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + inscritos.tamanio() + "/" + cuposMaximos
                + " cupos, " + creditos + " creditos)";
    }
}