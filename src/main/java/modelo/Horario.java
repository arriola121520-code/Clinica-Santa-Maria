package modelo;

import java.time.LocalTime;

public class Horario {
    private int id;
    private int medicoId;
    private int diaSemana;      // 1=Lunes ... 7=Domingo
    private LocalTime horaInicio;
    private LocalTime horaFin;

    public Horario() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicoId() { return medicoId; }
    public void setMedicoId(int medicoId) { this.medicoId = medicoId; }

    public int getDiaSemana() { return diaSemana; }
    public void setDiaSemana(int diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    public String getNombreDia() {
        String[] dias = {"", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        return (diaSemana >= 1 && diaSemana <= 7) ? dias[diaSemana] : "";
    }
}