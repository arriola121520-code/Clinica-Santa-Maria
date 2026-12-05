package controller;

import dao.CitaDAO;
import dao.HorarioDAO;
import dao.MedicoDAO;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import modelo.Cita;
import modelo.Franja;
import modelo.Medico;
import modelo.Paciente;
import service.CitaService;

public class CitaController {

    private final CitaService service = new CitaService(new CitaDAO(), new HorarioDAO(), new MedicoDAO());

    public void registrar(Paciente paciente, Medico medico, LocalDate fecha,
                          LocalTime hora, String observaciones) throws Exception {
        service.registrar(armar(0, paciente, medico, fecha, hora, observaciones));
    }

    public void modificar(int id, Paciente paciente, Medico medico, LocalDate fecha,
                          LocalTime hora, String observaciones) throws Exception {
        service.modificar(armar(id, paciente, medico, fecha, hora, observaciones));
    }

    public void cancelar(int id) throws Exception {
        service.cancelar(id);
    }

    public void marcarAtendida(int id) throws Exception {
        service.marcarAtendida(id);
    }

    public List<Cita> listar() throws Exception {
        return service.listar();
    }

    public List<Franja> obtenerFranjas(int medicoId, LocalDate fecha) throws Exception {
        return service.obtenerFranjas(medicoId, fecha);
    }

    public String resumenCapacidad(int medicoId, LocalDate fecha) throws Exception {
        return service.resumenCapacidad(medicoId, fecha);
    }

    public List<Cita> reporte(LocalDate desde, LocalDate hasta,
                              int medicoId, int especialidadId) throws Exception {
        return service.reporte(desde, hasta, medicoId, especialidadId);
    }

    public List<Medico> medicosPorEspecialidad(int especialidadId) throws Exception {
        return new MedicoDAO().listarPorEspecialidad(especialidadId);
    }

    private Cita armar(int id, Paciente paciente, Medico medico, LocalDate fecha,
                       LocalTime hora, String observaciones) {
        Cita c = new Cita();
        c.setId(id);
        c.setPaciente(paciente);
        c.setMedico(medico);
        c.setFecha(fecha);
        c.setHora(hora);
        c.setObservaciones(observaciones);
        return c;
    }
}


