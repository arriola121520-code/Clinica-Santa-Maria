package controller;

import dao.CitaDAO;
import dao.EspecialidadDAO;
import dao.MedicoDAO;
import dao.PacienteDAO;
import java.time.LocalDate;
import java.util.List;
import modelo.Cita;

public class DashboardController {

    private final CitaDAO citaDAO = new CitaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();

    public int citasHoy() throws Exception {
        return citaDAO.contarPorFecha(LocalDate.now());
    }

    public int pacientesActivos() throws Exception {
        return pacienteDAO.contarActivos();
    }

    public int medicosActivos() throws Exception {
        return medicoDAO.contarActivos();
    }

    public int especialidades() throws Exception {
        return especialidadDAO.contar();
    }

    public List<Cita> citasDelDia() throws Exception {
        return citaDAO.listarPorFecha(LocalDate.now());
    }
}