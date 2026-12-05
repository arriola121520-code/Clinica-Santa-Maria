package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import modelo.Especialidad;
import modelo.Medico;

public class MedicoDAO {

    private final PersonaDAO personaDAO = new PersonaDAO();

    private static final String SQL_SELECT_BASE
            = "SELECT m.id, m.cmp, m.estado, "
            + "       pe.id AS persona_id, pe.dni, pe.nombres, pe.apellidos, pe.telefono, pe.email, "
            + "       e.id AS esp_id, e.nombre AS esp_nombre "
            + "FROM medico m "
            + "INNER JOIN persona pe ON m.persona_id = pe.id "
            + "INNER JOIN especialidad e ON m.especialidad_id = e.id ";

    /**
     * Crea el médico reutilizando a la persona si su DNI ya existe (p. ej. ya
     * es paciente).
     */
    public void crear(Medico medico) throws Exception {
        String sql = "INSERT INTO medico (persona_id, cmp, especialidad_id, estado) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                int personaId = personaDAO.guardar(con, medico);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, personaId);
                    ps.setString(2, medico.getCmp());
                    ps.setInt(3, medico.getEspecialidad().getId());
                    ps.setBoolean(4, medico.isEstado());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public void actualizar(Medico medico) throws Exception {
        String sql = "UPDATE medico SET cmp=?, especialidad_id=? WHERE id=?";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                personaDAO.actualizar(con, medico.getPersonaId(), medico);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, medico.getCmp());
                    ps.setInt(2, medico.getEspecialidad().getId());
                    ps.setInt(3, medico.getId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public List<Medico> listar() throws Exception {
        return consultar(SQL_SELECT_BASE + "WHERE m.estado = TRUE ORDER BY pe.apellidos, pe.nombres");
    }

    public List<Medico> listarPorEspecialidad(int especialidadId) throws Exception {
        return consultar(SQL_SELECT_BASE + "WHERE m.estado = TRUE AND e.id = ? ORDER BY pe.apellidos, pe.nombres",
                especialidadId);
    }

    /**
     * No filtra por estado: el CMP es único aunque el médico esté dado de baja.
     */
    public Medico buscarPorCMP(String cmp) throws Exception {
        List<Medico> r = consultar(SQL_SELECT_BASE + "WHERE m.cmp = ?", cmp);
        return r.isEmpty() ? null : r.get(0);
    }

    public Medico buscarPorDni(String dni) throws Exception {
        List<Medico> r = consultar(SQL_SELECT_BASE + "WHERE pe.dni = ?", dni);
        return r.isEmpty() ? null : r.get(0);
    }

    public Medico buscarPorId(int id) throws Exception {
        List<Medico> r = consultar(SQL_SELECT_BASE + "WHERE m.id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    /**
     * Id de la persona (médico, paciente o ambos) con ese DNI, o 0 si no
     * existe.
     */
    public int personaIdPorDni(String dni) throws Exception {
        return personaDAO.idPorDni(dni);
    }

    public void eliminar(int id) throws Exception {
        String sql = "UPDATE medico SET estado = FALSE WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int contarActivos() throws Exception {
        String sql = "SELECT COUNT(*) FROM medico WHERE estado = TRUE";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private List<Medico> consultar(String sql, Object... params) throws Exception {
        List<Medico> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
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

    private Medico mapear(ResultSet rs) throws Exception {
        Medico m = new Medico();
        m.setId(rs.getInt("id"));
        m.setCmp(rs.getString("cmp"));
        m.setEstado(rs.getBoolean("estado"));
        m.setPersonaId(rs.getInt("persona_id"));
        m.setDni(rs.getString("dni"));
        m.setNombres(rs.getString("nombres"));
        m.setApellidos(rs.getString("apellidos"));
        m.setTelefono(rs.getString("telefono"));
        m.setEmail(rs.getString("email"));
        m.setEspecialidad(new Especialidad(rs.getInt("esp_id"), rs.getString("esp_nombre")));
        return m;
    }
}
