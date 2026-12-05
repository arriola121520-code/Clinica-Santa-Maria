package service;

import dao.HorarioDAO;
import dao.MedicoDAO;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import modelo.Horario;
import modelo.Medico;

public class MedicoService {

    private static final Pattern PATRON_DNI = Pattern.compile("^\\d{8}$");
    private static final Pattern PATRON_CMP = Pattern.compile("^CMP-\\d{5}$");
    private static final Pattern PATRON_EMAIL
            = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private final MedicoDAO medicoDAO;
    private final HorarioDAO horarioDAO;

    public MedicoService(MedicoDAO medicoDAO, HorarioDAO horarioDAO) {
        if (medicoDAO == null || horarioDAO == null) {
            throw new IllegalArgumentException("Los DAO no pueden ser nulos");
        }
        this.medicoDAO = medicoDAO;
        this.horarioDAO = horarioDAO;
    }

    public void registrarMedico(Medico medico) throws Exception {
        validarMedico(medico);

        if (medicoDAO.buscarPorCMP(medico.getCmp()) != null) {
            throw new Exception("Ya existe un médico registrado con el CMP " + medico.getCmp());
        }
        if (medicoDAO.buscarPorDni(medico.getDni()) != null) {
            throw new Exception("Ya existe un médico registrado con el DNI " + medico.getDni());
        }

        medico.setEstado(true);
        medicoDAO.crear(medico);

    }

    public void actualizarMedico(Medico medico) throws Exception {
        validarMedico(medico);
        if (medico.getId() <= 0 || medico.getPersonaId() <= 0) {
            throw new Exception("Seleccione un médico");
        }

        Medico otro = medicoDAO.buscarPorCMP(medico.getCmp());
        if (otro != null && otro.getId() != medico.getId()) {
            throw new Exception("Ya existe otro médico con el CMP " + medico.getCmp());
        }
        int personaId = medicoDAO.personaIdPorDni(medico.getDni());
        if (personaId != 0 && personaId != medico.getPersonaId()) {
            throw new Exception("El DNI " + medico.getDni() + " pertenece a otra persona");
        }
        medicoDAO.actualizar(medico);
    }

    public List<Medico> listarMedicos() throws Exception {
        return medicoDAO.listar();
    }

    public Medico buscarPorCMP(String cmp) throws Exception {
        if (cmp == null || !PATRON_CMP.matcher(cmp.trim()).matches()) {
            throw new Exception("El CMP debe tener el formato CMP-12345");
        }
        return medicoDAO.buscarPorCMP(cmp.trim());
    }

    public void eliminarMedico(int id) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione un médico");
        }
        medicoDAO.eliminar(id);
    }

    // =================== GESTIÓN DE HORARIOS ===================
    public List<Horario> listarHorariosPorMedico(int medicoId) throws Exception {
        if (medicoId <= 0) {
            return new ArrayList<>();
        }
        return horarioDAO.listarPorMedico(medicoId);
    }

    public void agregarHorario(Horario h) throws Exception {
        if (h == null || h.getMedicoId() <= 0) {
            throw new Exception("Seleccione un médico válido");
        }
        if (h.getDiaSemana() < 1 || h.getDiaSemana() > 7) {
            throw new Exception("Seleccione un día de la semana válido");
        }
        if (h.getHoraInicio() == null || h.getHoraFin() == null) {
            throw new Exception("Indique la hora de inicio y fin");
        }
        if (!h.getHoraFin().isAfter(h.getHoraInicio())) {
            throw new Exception("La hora de fin debe ser mayor a la hora de inicio");
        }

        long minutos = Duration.between(h.getHoraInicio(), h.getHoraFin()).toMinutes();
        if (minutos < 30) {
            throw new Exception("El horario debe durar al menos 30 minutos (1 cita)");
        }

        // Validar que el nuevo horario no se cruce con otro ya registrado ese mismo día
        List<Horario> existentes = horarioDAO.listarPorMedicoYDia(h.getMedicoId(), h.getDiaSemana());
        for (Horario ex : existentes) {
            boolean seCruza = h.getHoraInicio().isBefore(ex.getHoraFin())
                    && h.getHoraFin().isAfter(ex.getHoraInicio());
            if (seCruza) {
                throw new Exception("El turno se cruza con otro horario ya registrado ("
                        + ex.getHoraInicio() + " - " + ex.getHoraFin() + ")");
            }
        }

        horarioDAO.crear(h);
    }

    public void eliminarHorario(int horarioId) throws Exception {
        if (horarioId <= 0) {
            throw new Exception("Seleccione un horario de la tabla");
        }
        horarioDAO.eliminar(horarioId);
    }

    private void validarMedico(Medico m) throws Exception {
        if (m == null) {
            throw new Exception("El médico no puede ser nulo");
        }
        if (m.getDni() == null || !PATRON_DNI.matcher(m.getDni().trim()).matches()) {
            throw new Exception("El DNI debe tener 8 dígitos");
        }
        if (m.getCmp() == null || !PATRON_CMP.matcher(m.getCmp().trim()).matches()) {
            throw new Exception("El CMP debe tener el formato CMP-12345");
        }
        if (m.getNombres() == null || m.getNombres().trim().isEmpty()) {
            throw new Exception("Los nombres son obligatorios");
        }
        if (m.getApellidos() == null || m.getApellidos().trim().isEmpty()) {
            throw new Exception("Los apellidos son obligatorios");
        }
        if (m.getEspecialidad() == null || m.getEspecialidad().getId() <= 0) {
            throw new Exception("Debe seleccionar una especialidad");
        }

        if (m.getEmail() != null && !m.getEmail().trim().isEmpty()
                && !PATRON_EMAIL.matcher(m.getEmail().trim()).matches()) {
            throw new Exception("El formato del email no es válido");
        }
        if (m.getTelefono() != null && !m.getTelefono().trim().isEmpty()
                && !PATRON_TELEFONO.matcher(m.getTelefono().trim()).matches()) {
            throw new Exception("El teléfono debe tener 9 dígitos");
        }
        m.setDni(m.getDni().trim());
        m.setCmp(m.getCmp().trim());
        m.setNombres(m.getNombres().trim());
        m.setApellidos(m.getApellidos().trim());
    }
}
