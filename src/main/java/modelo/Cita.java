
package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad que representa la tabla CITA de la base de datos.
 * Contiene referencias a otras entidades (Paciente, Medico, Especialidad).
 */
public class Cita {
    
    private int id;
    private Paciente paciente;
    private Medico medico;
    private Especialidad especialidad;
    private LocalDate fecha;
    private LocalTime hora;
    private String estado; // PROGRAMADA, ATENDIDA, CANCELADA
    private String observaciones;
    private LocalDate fechaRegistro;
    private Usuario usuarioRegistro;
    
    // Constructores
    public Cita() {
    }
    
    public Cita(int id, Paciente paciente, Medico medico, Especialidad especialidad,
                LocalDate fecha, LocalTime hora, String estado, String observaciones) {
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.especialidad = especialidad;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.observaciones = observaciones;
    }
    
    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    
    public Medico getMedico() { return medico; }
    public void setMedico(Medico medico) { this.medico = medico; }
    
    public Especialidad getEspecialidad() { return especialidad; }
    public void setEspecialidad(Especialidad especialidad) { 
        this.especialidad = especialidad; 
    }
    
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { 
        this.observaciones = observaciones; 
    }
    
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { 
        this.fechaRegistro = fechaRegistro; 
    }
    
    public Usuario getUsuarioRegistro() { return usuarioRegistro; }
    public void setUsuarioRegistro(Usuario usuarioRegistro) { 
        this.usuarioRegistro = usuarioRegistro; 
    }
    
    @Override
    public String toString() {
        return "Cita #" + id + " - " + paciente.getNombreCompleto() + 
               " con " + medico.getNombreCompleto() + 
               " el " + fecha + " a las " + hora;
    }
}
