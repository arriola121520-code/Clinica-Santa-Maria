package service;

import dao.CitaDAO;
import dao.HorarioDAO;
import dao.MedicoDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.Cita;
import modelo.Franja;
import modelo.Horario;
import modelo.Medico;

public class CitaService {

    private static final int MINUTOS_FRANJA = 30;

    private final CitaDAO citaDAO;
    private final HorarioDAO horarioDAO;
    private final MedicoDAO medicoDAO;

    public CitaService(CitaDAO citaDAO, HorarioDAO horarioDAO, MedicoDAO medicoDAO) {
        this.citaDAO = citaDAO;
        this.horarioDAO = horarioDAO;
        this.medicoDAO = medicoDAO;
    }

    public void registrar(Cita c) throws Exception {
        validar(c, 0);
        c.setEstado("PROGRAMADA");
        citaDAO.crear(c);
    }

    public void modificar(Cita c) throws Exception {
        if (c.getId() <= 0) {
            throw new Exception("Seleccione una cita");
        }
        validar(c, c.getId());
        citaDAO.actualizar(c);
    }

    public void cancelar(int id) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione una cita");
        }
        citaDAO.cambiarEstado(id, "CANCELADA");
    }

    public void marcarAtendida(int id) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione una cita");
        }
        citaDAO.cambiarEstado(id, "ATENDIDA");
    }

    public List<Cita> listar() throws Exception {
        return citaDAO.listar();
    }

    public List<Cita> reporte(LocalDate desde, LocalDate hasta,
            int medicoId, int especialidadId) throws Exception {
        if (desde == null || hasta == null) {
            throw new Exception("Indique el rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new Exception("La fecha final no puede ser anterior a la inicial");
        }
        return citaDAO.listarPorRango(desde, hasta, medicoId, especialidadId);
    }

    //Para calcular los cupos que se tendra segun el horario del doctor
    public int calcularCapacidadPorHorario(int medicoId, LocalDate fecha) throws Exception {
        List<Horario> horarios = horarioDAO.listarPorMedicoYDia(medicoId, fecha.getDayOfWeek().getValue());
        int totalCupos = 0;

        for (Horario h : horarios) {
            LocalTime hora = h.getHoraInicio();
            while (!hora.plusMinutes(MINUTOS_FRANJA).isAfter(h.getHoraFin())) {
                totalCupos++;
                hora = hora.plusMinutes(MINUTOS_FRANJA);
            }
        }
        return totalCupos;
    }

    /**
     * Franjas de 30 min de un médico en una fecha. Lista vacía = no labora.
     */
    public List<Franja> obtenerFranjas(int medicoId, LocalDate fecha) throws Exception {
        List<Franja> franjas = new ArrayList<>();
        List<Horario> horarios = horarioDAO.listarPorMedicoYDia(medicoId, fecha.getDayOfWeek().getValue());
        List<Cita> citas = citaDAO.listarPorMedicoYFecha(medicoId, fecha);

        for (Horario h : horarios) {
            LocalTime hora = h.getHoraInicio();
            while (!hora.plusMinutes(MINUTOS_FRANJA).isAfter(h.getHoraFin())) {
                Cita ocupada = null;
                for (Cita c : citas) {
                    if (c.getHora().equals(hora)) {
                        ocupada = c;
                        break;
                    }
                }
                if (ocupada != null) {
                    String detalle = ocupada.getPaciente().getNombreCompleto();
                    if (ocupada.getObservaciones() != null && !ocupada.getObservaciones().isEmpty()) {
                        detalle += " - " + ocupada.getObservaciones();
                    }
                    franjas.add(new Franja(hora, Franja.OCUPADO, detalle));
                } else {
                    franjas.add(new Franja(hora, Franja.DISPONIBLE, ""));
                }
                hora = hora.plusMinutes(MINUTOS_FRANJA);
            }
        }
        return franjas;
    }

    /**
     * Texto como "Citas del día: 3 de 8".
     */
    public String resumenCapacidad(int medicoId, LocalDate fecha) throws Exception {
        int capacidadReal = calcularCapacidadPorHorario(medicoId, fecha);
        if (capacidadReal == 0) {
            return "El médico no atiende este día";
        }
        int usadas = citaDAO.contarPorMedicoYFecha(medicoId, fecha, 0);
        return "Citas del día: " + usadas + " de " + capacidadReal;
    }

    private void validar(Cita c, int excluirId) throws Exception {
        if (c.getPaciente() == null || c.getPaciente().getId() <= 0) {
            throw new Exception("Seleccione un paciente");
        }
        if (c.getMedico() == null || c.getMedico().getId() <= 0) {
            throw new Exception("Seleccione un médico");
        }
        if (c.getFecha() == null) {
            throw new Exception("Indique la fecha");
        }
        if (c.getHora() == null) {
            throw new Exception("Seleccione la hora");
        }
        if (c.getPaciente().getPersonaId() > 0
                && c.getPaciente().getPersonaId() == c.getMedico().getPersonaId()) {
            throw new Exception("Un médico no puede atenderse a sí mismo");
        }
        if (LocalDateTime.of(c.getFecha(), c.getHora()).isBefore(LocalDateTime.now())) {
            throw new Exception("No se puede programar una cita en el pasado");
        }

        boolean dentroDeHorario = false;
        for (Franja f : obtenerFranjas(c.getMedico().getId(), c.getFecha())) {
            if (f.getHora().equals(c.getHora())) {
                dentroDeHorario = true;
                break;
            }
        }
        if (!dentroDeHorario) {
            throw new Exception("El médico no atiende en esa fecha y hora");
        }

        int capacidadReal = calcularCapacidadPorHorario(c.getMedico().getId(), c.getFecha());
        if (citaDAO.contarPorMedicoYFecha(c.getMedico().getId(), c.getFecha(), excluirId)
                >= capacidadReal) {
            throw new Exception("El médico alcanzó su capacidad máxima de " + capacidadReal
                    + " citas para su horario de ese día");
        }
        //Verifica que la hora del médico no esté ocupada por otro paciente
        if (citaDAO.existeCita(c.getMedico().getId(), c.getFecha(), c.getHora(), excluirId)) {
            throw new Exception("El médico ya tiene una cita en esa fecha y hora");
        }
        //Verifica que el paciente no tenga otra cita con el mismo médico ese día
        if (citaDAO.existeCitaPacienteMedicoFecha(c.getPaciente().getId(), c.getMedico().getId(), c.getFecha(), excluirId)) {
            throw new Exception("El paciente ya cuenta con una cita programada o atendida con este médico en la fecha seleccionada");
        }
        // Verifica que el paciente no tenga otra cita a la misma hora con otro médico
        if (citaDAO.existeCitaPacienteFechaHora(c.getPaciente().getId(), c.getFecha(), c.getHora(), excluirId)) {
            throw new Exception("El paciente ya tiene otra cita programada a esa misma fecha y hora con otro médico");
        }
    }
}
