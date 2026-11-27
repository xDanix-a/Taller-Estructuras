package modelo;

// Una linea del CSV: que estudiante quiere inscribirse en que materia
public record SolicitudInscripcion(String idEstudiante, String codigoMateria, int linea) {
}