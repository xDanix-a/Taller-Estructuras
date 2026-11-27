package operaciones;

import excepciones.HorarioConflictivoException;
import modelo.HorarioAsignado;
import modelo.Materia;

// Cubre tres casos con el mismo codigo:
//   reservar: antes = null,  despues = H
//   liberar:  antes = H,     despues = null
//   cambiar:  antes = H1,    despues = H2
// 'materia' puede ser null si la reserva no esta ligada a ninguna materia
public class CambiarHorarioOp extends Operacion {

    private final Materia materia;
    private final HorarioAsignado antes;
    private final HorarioAsignado despues;

    public CambiarHorarioOp(Materia materia, HorarioAsignado antes, HorarioAsignado despues) {
        this.materia = materia;
        this.antes = antes;
        this.despues = despues;
    }

    // Aplica el cambio. Si la nueva franja choca, restaura la anterior y lanza la excepcion
    public void ejecutar() throws HorarioConflictivoException {
        if (antes != null) {
            liberar(antes);
        }
        if (despues != null) {
            try {
                reservar(despues);
            } catch (HorarioConflictivoException e) {
                if (antes != null) {
                    reservarSeguro(antes);   // volver al estado anterior
                }
                throw e;
            }
        }
        if (materia != null) {
            materia.setHorario(despues);
        }
    }

    private void liberar(HorarioAsignado h) {
        h.getAula().liberar(h.getDia(), h.getHora(), h.getDuracion());
    }

    private void reservar(HorarioAsignado h) throws HorarioConflictivoException {
        h.getAula().reservar(h.getDia(), h.getHora(), h.getDuracion());
    }

    // Reserva una franja que SABEMOS que esta libre (la acabamos de liberar)
    private void reservarSeguro(HorarioAsignado h) {
        try {
            reservar(h);
        } catch (HorarioConflictivoException e) {
            throw new IllegalStateException("Estado inconsistente al restaurar el horario: "
                    + e.getMessage());
        }
    }

    @Override
    public String deshacer() {
        if (despues != null) {
            liberar(despues);
        }
        if (antes != null) {
            reservarSeguro(antes);
        }
        if (materia != null) {
            materia.setHorario(antes);
        }
        return "Se revirtio el cambio de horario (" + describir(despues) + " -> "
                + describir(antes) + ")";
    }

    @Override
    public String rehacer() {
        try {
            ejecutar();
        } catch (HorarioConflictivoException e) {
            throw new IllegalStateException("No se pudo rehacer: " + e.getMessage());
        }
        return "Horario aplicado (" + describir(antes) + " -> " + describir(despues) + ")";
    }

    private String describir(HorarioAsignado h) {
        return h == null ? "sin horario" : h.toString();
    }
}