package modelo;

import util.Constantes;

// Una franja horaria (aula + dia + hora + duracion) asignada a una materia
public class HorarioAsignado {

    private final Aula aula;
    private final int dia;
    private final int hora;
    private final int duracion;

    public HorarioAsignado(Aula aula, int dia, int hora, int duracion) {
        this.aula = aula;
        this.dia = dia;
        this.hora = hora;
        this.duracion = duracion;
    }

    public Aula getAula() {
        return aula;
    }

    public int getDia() {
        return dia;
    }

    public int getHora() {
        return hora;
    }

    public int getDuracion() {
        return duracion;
    }

    // True si es exactamente la misma franja
    public boolean coincideCon(Aula otraAula, int otroDia, int otraHora, int otraDuracion) {
        return aula.equals(otraAula) && dia == otroDia && hora == otraHora && duracion == otraDuracion;
    }

    @Override
    public String toString() {
        return "Aula " + aula.getNombre() + ", " + Constantes.DIAS[dia] + " " + hora
                + ":00 (" + duracion + "h)";
    }
}