package controller;

import dao.EspecialidadDAO;
import dao.HorarioDAO;
import dao.MedicoDAO;
import java.time.LocalTime;
import java.util.List;
import modelo.Especialidad;
import modelo.Horario;
import modelo.Medico;
import service.MedicoService;

public class MedicoController {

    private final MedicoService service = new MedicoService(new MedicoDAO(), new HorarioDAO());

    public void guardar(String dni, String cmp, String nombres, String apellidos,
            Especialidad especialidad, String telefono, String email
    ) throws Exception {
        service.registrarMedico(armar(dni, cmp, nombres, apellidos, especialidad,
                telefono, email));
    }

    /**
     * El médico se identifica por su CMP original (por si se corrige el CMP).
     */
    public void editar(String cmpOriginal, String dni, String cmp, String nombres, String apellidos,
            Especialidad especialidad, String telefono, String email
    ) throws Exception {
        Medico actual = service.buscarPorCMP(cmpOriginal);
        if (actual == null) {
            throw new Exception("No se encontró el médico con CMP " + cmpOriginal);
        }
        Medico m = armar(dni, cmp, nombres, apellidos, especialidad, telefono, email);
        m.setId(actual.getId());               // uso interno, no lo ve el usuario
        m.setPersonaId(actual.getPersonaId());
        service.actualizarMedico(m);
    }

    public void eliminar(String cmp) throws Exception {
        Medico actual = service.buscarPorCMP(cmp);
        if (actual == null) {
            throw new Exception("No se encontró el médico con CMP " + cmp);
        }
        service.eliminarMedico(actual.getId());
    }

    public List<Medico> listar() throws Exception {
        return service.listarMedicos();
    }

    public List<Especialidad> listarEspecialidades() throws Exception {
        return new EspecialidadDAO().listar();
    }
    
    // =================== HORARIOS ===================

    public List<Horario> listarHorarios(int medicoId) throws Exception {
        return service.listarHorariosPorMedico(medicoId);
    }

    public void agregarHorario(int medicoId, int diaSemana, LocalTime inicio, LocalTime fin) throws Exception {
        Horario h = new Horario();
        h.setMedicoId(medicoId);
        h.setDiaSemana(diaSemana);
        h.setHoraInicio(inicio);
        h.setHoraFin(fin);
        service.agregarHorario(h);
    }

    public void eliminarHorario(int horarioId) throws Exception {
        service.eliminarHorario(horarioId);
    }

    private Medico armar(String dni, String cmp, String nombres, String apellidos,
            Especialidad especialidad, String telefono, String email) {
        Medico m = new Medico();
        m.setDni(dni);
        m.setCmp(cmp);
        m.setNombres(nombres);
        m.setApellidos(apellidos);
        m.setEspecialidad(especialidad);
        m.setTelefono(telefono);
        m.setEmail(email);

        return m;
    }
}
