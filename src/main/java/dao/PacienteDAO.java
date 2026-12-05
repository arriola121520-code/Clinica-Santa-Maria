package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import modelo.Paciente;

public class PacienteDAO {

    private final PersonaDAO personaDAO = new PersonaDAO();

    private static final String BASE =
        "SELECT p.id, p.fecha_nacimiento, p.direccion, p.estado, " +
        "       pe.id AS persona_id, pe.dni, pe.nombres, pe.apellidos, pe.telefono, pe.email " +
        "FROM paciente p INNER JOIN persona pe ON p.persona_id = pe.id ";

    /** Crea el paciente reutilizando a la persona si su DNI ya existe (p. ej. ya es médico). */
    public void crear(Paciente p) throws Exception {
        String sql = "INSERT INTO paciente (persona_id, fecha_nacimiento, direccion, estado) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                int personaId = personaDAO.guardar(con, p);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, personaId);
                    ps.setDate(2, p.getFechaNacimiento() != null ? Date.valueOf(p.getFechaNacimiento()) : null);
                    ps.setString(3, p.getDireccion());
                    ps.setBoolean(4, p.isEstado());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    /** El DNI no cambia: solo se actualizan los datos de la persona y del paciente. */
    public void actualizar(Paciente p) throws Exception {
        String sql = "UPDATE paciente SET fecha_nacimiento=?, direccion=? WHERE id=?";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                personaDAO.actualizar(con, p.getPersonaId(), p);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setDate(1, p.getFechaNacimiento() != null ? Date.valueOf(p.getFechaNacimiento()) : null);
                    ps.setString(2, p.getDireccion());
                    ps.setInt(3, p.getId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public List<Paciente> listar() throws Exception {
        return consultar(BASE + "WHERE p.estado = TRUE ORDER BY pe.apellidos, pe.nombres");
    }

    /** Búsqueda parcial por DNI, nombres o apellidos. */
    public List<Paciente> buscar(String texto) throws Exception {
        String patron = "%" + texto + "%";
        return consultar(BASE + "WHERE p.estado = TRUE AND (pe.dni LIKE ? OR pe.nombres LIKE ? OR pe.apellidos LIKE ?) "
                + "ORDER BY pe.apellidos, pe.nombres", patron, patron, patron);
    }

    /** No filtra por estado: el DNI es único aunque el paciente esté dado de baja. */
    public Paciente buscarPorDni(String dni) throws Exception {
        List<Paciente> r = consultar(BASE + "WHERE pe.dni = ?", dni);
        return r.isEmpty() ? null : r.get(0);
    }

    public int personaIdPorDni(String dni) throws Exception {
        return personaDAO.idPorDni(dni);
    }

    public void eliminar(int id) throws Exception {
        String sql = "UPDATE paciente SET estado = FALSE WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int contarActivos() throws Exception {
        String sql = "SELECT COUNT(*) FROM paciente WHERE estado = TRUE";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private List<Paciente> consultar(String sql, Object... params) throws Exception {
        List<Paciente> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Paciente mapear(ResultSet rs) throws Exception {
        Paciente p = new Paciente();
        p.setId(rs.getInt("id"));
        Date fn = rs.getDate("fecha_nacimiento");
        p.setFechaNacimiento(fn != null ? fn.toLocalDate() : null);
        p.setDireccion(rs.getString("direccion"));
        p.setEstado(rs.getBoolean("estado"));
        p.setPersonaId(rs.getInt("persona_id"));
        p.setDni(rs.getString("dni"));
        p.setNombres(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setTelefono(rs.getString("telefono"));
        p.setEmail(rs.getString("email"));
        return p;
    }
}
