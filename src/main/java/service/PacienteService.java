package service;

import dao.PacienteDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import modelo.Paciente;
import dao.PersonaDAO;
import modelo.Persona;

public class PacienteService {

    private static final Pattern PATRON_DNI = Pattern.compile("^\\d{8}$");
    private static final Pattern PATRON_EMAIL
            = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private final PacienteDAO pacienteDAO;
    private final PersonaDAO personaDAO = new PersonaDAO();

    public PacienteService(PacienteDAO pacienteDAO) {
        if (pacienteDAO == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo");
        }
        this.pacienteDAO = pacienteDAO;
    }

    /**
     * Si la persona ya existe (p. ej. es médico) se reutilizan sus datos
     * personales.
     */
    public void registrarPaciente(Paciente p) throws Exception {
        validar(p);
        if (pacienteDAO.buscarPorDni(p.getDni()) != null) {
            throw new Exception("Ya existe un paciente con el DNI " + p.getDni());
        }
        p.setEstado(true);
        pacienteDAO.crear(p);
    }

    /**
     * El paciente se identifica por su DNI, que no se modifica.
     */
    public void actualizarPaciente(Paciente p) throws Exception {
        validar(p);
        Paciente actual = pacienteDAO.buscarPorDni(p.getDni());
        if (actual == null) {
            throw new Exception("No existe un paciente con el DNI " + p.getDni());
        }
        p.setId(actual.getId());
        p.setPersonaId(actual.getPersonaId());
        pacienteDAO.actualizar(p);
    }

    public Paciente buscarPorDni(String dni) throws Exception {
        if (dni == null || !PATRON_DNI.matcher(dni.trim()).matches()) {
            throw new Exception("El DNI debe tener 8 dígitos");
        }
        return pacienteDAO.buscarPorDni(dni.trim());
    }

    public Persona buscarPersonaPorDni(String dni) throws Exception {
        if (dni == null || !PATRON_DNI.matcher(dni.trim()).matches()) {
            return null;
        }
        return personaDAO.buscarPorDni(dni.trim());
    }

    public List<Paciente> listarPacientes() throws Exception {
        return pacienteDAO.listar();
    }

    public List<Paciente> buscar(String texto) throws Exception {
        if (texto == null || texto.trim().isEmpty()) {
            return pacienteDAO.listar();
        }
        return pacienteDAO.buscar(texto.trim());
    }

    public void eliminarPaciente(String dni) throws Exception {
        Paciente p = buscarPorDni(dni);
        if (p == null) {
            throw new Exception("No existe un paciente con el DNI " + dni);
        }
        pacienteDAO.eliminar(p.getId());
    }

    public int contarActivos() throws Exception {
        return pacienteDAO.contarActivos();
    }

    private void validar(Paciente p) throws Exception {
        if (p == null) {
            throw new Exception("El paciente no puede ser nulo");
        }
        if (p.getDni() == null || !PATRON_DNI.matcher(p.getDni().trim()).matches()) {
            throw new Exception("El DNI debe tener 8 dígitos");
        }
        if (p.getNombres() == null || p.getNombres().trim().isEmpty()) {
            throw new Exception("Los nombres son obligatorios");
        }
        if (p.getApellidos() == null || p.getApellidos().trim().isEmpty()) {
            throw new Exception("Los apellidos son obligatorios");
        }
        if (p.getFechaNacimiento() != null && p.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new Exception("La fecha de nacimiento no puede ser futura");
        }
        if (p.getTelefono() != null && !p.getTelefono().trim().isEmpty()
                && !PATRON_TELEFONO.matcher(p.getTelefono().trim()).matches()) {
            throw new Exception("El teléfono debe tener 9 dígitos");
        }
        if (p.getEmail() != null && !p.getEmail().trim().isEmpty()
                && !PATRON_EMAIL.matcher(p.getEmail().trim()).matches()) {
            throw new Exception("El formato del email no es válido");
        }
        p.setDni(p.getDni().trim());
        p.setNombres(p.getNombres().trim());
        p.setApellidos(p.getApellidos().trim());
    }
}
