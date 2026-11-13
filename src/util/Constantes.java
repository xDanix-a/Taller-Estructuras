package util;

public final class Constantes {

    // Indice 0 = Domingo ... 6 = Sabado
    public static final String[] DIAS = {
        "Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado"
    };

    public static final int DIAS_SEMANA = 7;
    public static final int HORAS_DIA = 24;

    public static final int MAX_SEMESTRES = 10;
    public static final int MAX_MATERIAS_SEMESTRE = 20;

    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 5.0;
    public static final double NOTA_APROBATORIA = 3.0;

    private Constantes() {
        // No se pueden crear objetos de esta clase
    }
}