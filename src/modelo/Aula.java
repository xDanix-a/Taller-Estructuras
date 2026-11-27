package modelo;

import excepciones.HorarioConflictivoException;
import util.Constantes;

public class Aula {

    private final String nombre;
    private final int capacidad;

    // Matriz de disponibilidad: filas = dias (0=Domingo...6=Sabado), columnas = horas (0-23)
    // true = ocupado, false = libre
    private final boolean[][] horario = new boolean[Constantes.DIAS_SEMANA][Constantes.HORAS_DIA];

    public Aula(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    // Revisa que dia, hora y duracion tengan sentido
    public void validar(int dia, int hora, int duracion) {
        if (dia < 0 || dia >= Constantes.DIAS_SEMANA) {
            throw new IllegalArgumentException("Dia invalido (0=Domingo ... 6=Sabado)");
        }
        if (hora < 0 || hora >= Constantes.HORAS_DIA) {
            throw new IllegalArgumentException("Hora invalida (0 a 23)");
        }
        if (duracion < 1 || hora + duracion > Constantes.HORAS_DIA) {
            throw new IllegalArgumentException(
                    "Duracion invalida: debe ser de 1 hora o mas y terminar antes de las 24:00");
        }
    }

    // True si esa hora esta LIBRE
    public boolean consultarDisponibilidad(int dia, int hora) {
        validar(dia, hora, 1);
        return !horario[dia][hora];
    }

    // Primero VERIFICA todas las horas; solo si todas estan libres las marca
    public void reservar(int dia, int hora, int duracion) throws HorarioConflictivoException {
        validar(dia, hora, duracion);
        for (int h = hora; h < hora + duracion; h++) {
            if (horario[dia][h]) {
                throw new HorarioConflictivoException(
                        Constantes.DIAS[dia] + " " + h + ":00 ya esta reservado");
            }
        }
        for (int h = hora; h < hora + duracion; h++) {
            horario[dia][h] = true;
        }
    }

    public void liberar(int dia, int hora, int duracion) {
        validar(dia, hora, duracion);
        for (int h = hora; h < hora + duracion; h++) {
            horario[dia][h] = false;
        }
    }

    // Texto con las horas ocupadas de un dia
    public String resumenDia(int dia) {
        validar(dia, 0, 1);
        StringBuilder sb = new StringBuilder();
        for (int h = 0; h < Constantes.HORAS_DIA; h++) {
            if (horario[dia][h]) {
                sb.append(h).append(":00 ");
            }
        }
        return sb.length() == 0 ? "(sin reservas)" : sb.toString().trim();
    }

    @Override
    public String toString() {
        return nombre + " (capacidad " + capacidad + ")";
    }
}