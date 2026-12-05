package modelo;

import java.time.LocalDate;

public class Paciente extends Persona {
    private int id;
    private LocalDate fechaNacimiento;
    private String direccion;
    private boolean estado;

    public Paciente() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    @Override
    public String toString() {
        return getNombreCompleto() + " - DNI: " + getDni();
    }
}
