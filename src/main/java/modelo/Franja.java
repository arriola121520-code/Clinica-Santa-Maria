package modelo;

import java.time.LocalTime;

public class Franja {

    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String OCUPADO = "OCUPADO";

    private LocalTime hora;
    private String estado;    // DISPONIBLE u OCUPADO
    private String detalle;   // "Juan Pérez - Rutina" si está ocupada, vacío si está libre

    public Franja(LocalTime hora, String estado, String detalle) {
        this.hora = hora;
        this.estado = estado;
        this.detalle = detalle;
    }

    public LocalTime getHora() { return hora; }
    public String getEstado() { return estado; }
    public String getDetalle() { return detalle; }

    public boolean isDisponible() {
        return DISPONIBLE.equals(estado);
    }

    @Override
    public String toString() {
        return hora + " - " + estado;
    }
}