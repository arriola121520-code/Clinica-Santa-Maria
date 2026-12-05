package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Preseleccion {
    public static Medico medico;
    public static LocalDate fecha;
    public static LocalTime hora;

    private Preseleccion() {}

    public static void limpiar() {
        medico = null;
        fecha = null;
        hora = null;
    }
}
