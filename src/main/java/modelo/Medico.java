package modelo;

public class Medico extends Persona {
    private int id;
    private String cmp;
    private Especialidad especialidad;
    //private int capacidadDiaria;    máximo de citas por día
    private boolean estado;

    public Medico() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCmp() { return cmp; }
    public void setCmp(String cmp) { this.cmp = cmp; }

    public Especialidad getEspecialidad() { return especialidad; }
    public void setEspecialidad(Especialidad especialidad) { this.especialidad = especialidad; }

    //public int getCapacidadDiaria() { return capacidadDiaria; }
    //public void setCapacidadDiaria(int capacidadDiaria) { this.capacidadDiaria = capacidadDiaria; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Dr. " + getNombreCompleto() + " - CMP: " + cmp;
    }
}
