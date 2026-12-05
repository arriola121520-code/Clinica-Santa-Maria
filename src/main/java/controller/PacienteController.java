package controller;

import dao.PacienteDAO;
import java.time.LocalDate;
import java.util.List;
import modelo.Paciente;
import modelo.Persona;
import service.PacienteService;


public class PacienteController {

    private final PacienteService service = new PacienteService(new PacienteDAO());

    public void guardar(String dni, String nombres, String apellidos, LocalDate fechaNac,
                        String telefono, String email, String direccion) throws Exception {
        service.registrarPaciente(armar(dni, nombres, apellidos, fechaNac, telefono, email, direccion));
    }

    /** El paciente se identifica solo por su DNI. */
    public void editar(String dni, String nombres, String apellidos, LocalDate fechaNac,
                       String telefono, String email, String direccion) throws Exception {
        service.actualizarPaciente(armar(dni, nombres, apellidos, fechaNac, telefono, email, direccion));
    }

    public void eliminar(String dni) throws Exception {
        service.eliminarPaciente(dni);
    }

    public Paciente buscarPorDni(String dni) throws Exception {
        return service.buscarPorDni(dni);
    }

    public List<Paciente> listar() throws Exception {
        return service.listarPacientes();
    }

    public List<Paciente> buscar(String texto) throws Exception {
        return service.buscar(texto);
    }

    private Paciente armar(String dni, String nombres, String apellidos, LocalDate fechaNac,
                           String telefono, String email, String direccion) {
        Paciente p = new Paciente();
        p.setDni(dni);
        p.setNombres(nombres);
        p.setApellidos(apellidos);
        p.setFechaNacimiento(fechaNac);
        p.setTelefono(telefono);
        p.setEmail(email);
        p.setDireccion(direccion);
        return p;
    }
    public Persona buscarPersonaPorDni(String dni) throws Exception {
    return service.buscarPersonaPorDni(dni);
}

}
