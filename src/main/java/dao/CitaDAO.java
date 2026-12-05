package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.Cita;
import modelo.Especialidad;
import modelo.Medico;
import modelo.Paciente;

public class CitaDAO {

    private static final String BASE
            = "SELECT c.id, c.fecha, c.hora, c.observaciones, c.estado, "
            + "       p.id AS pac_id, pp.id AS pac_persona_id, pp.dni, "
            + "       pp.nombres AS pac_nombres, pp.apellidos AS pac_apellidos, "
            + "       m.id AS med_id, m.cmp, pm.id AS med_persona_id, "
            + "       pm.nombres AS med_nombres, pm.apellidos AS med_apellidos, "
            + "       e.id AS esp_id, e.nombre AS esp_nombre "
            + "FROM cita c "
            + "INNER JOIN paciente p ON c.paciente_id = p.id "
            + "INNER JOIN persona pp ON p.persona_id = pp.id "
            + "INNER JOIN medico m ON c.medico_id = m.id "
            + "INNER JOIN persona pm ON m.persona_id = pm.id "
            + "INNER JOIN especialidad e ON m.especialidad_id = e.id ";

    public void crear(Cita c) throws Exception {
        String sql = "INSERT INTO cita (paciente_id, medico_id, fecha, hora, observaciones, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getPaciente().getId());
            ps.setInt(2, c.getMedico().getId());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setTime(4, Time.valueOf(c.getHora()));
            ps.setString(5, c.getObservaciones());
            ps.setString(6, c.getEstado());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cita c) throws Exception {
        String sql = "UPDATE cita SET paciente_id=?, medico_id=?, fecha=?, hora=?, observaciones=? WHERE id=?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getPaciente().getId());
            ps.setInt(2, c.getMedico().getId());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setTime(4, Time.valueOf(c.getHora()));
            ps.setString(5, c.getObservaciones());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int id, String estado) throws Exception {
        String sql = "UPDATE cita SET estado = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<Cita> listar() throws Exception {
        return consultar(BASE + "ORDER BY c.fecha DESC, c.hora DESC", new Object[]{});
    }

    public List<Cita> listarPorFecha(LocalDate fecha) throws Exception {
        return consultar(BASE + "WHERE c.fecha = ? AND c.estado <> 'CANCELADA' ORDER BY c.hora",
                new Object[]{Date.valueOf(fecha)});
    }

    public List<Cita> listarPorMedicoYFecha(int medicoId, LocalDate fecha) throws Exception {
        return consultar(BASE + "WHERE c.medico_id = ? AND c.fecha = ? AND c.estado <> 'CANCELADA' ORDER BY c.hora",
                new Object[]{medicoId, Date.valueOf(fecha)});
    }

    /**
     * medicoId o especialidadId = 0 significa "todos".
     */
    public List<Cita> listarPorRango(LocalDate desde, LocalDate hasta,
            int medicoId, int especialidadId) throws Exception {
        StringBuilder sql = new StringBuilder(BASE + "WHERE c.fecha BETWEEN ? AND ? ");
        List<Object> params = new ArrayList<>();
        params.add(Date.valueOf(desde));
        params.add(Date.valueOf(hasta));
        if (medicoId > 0) {
            sql.append("AND m.id = ? ");
            params.add(medicoId);
        }
        if (especialidadId > 0) {
            sql.append("AND e.id = ? ");
            params.add(especialidadId);
        }
        sql.append("ORDER BY c.fecha, c.hora");
        return consultar(sql.toString(), params.toArray());
    }

    public boolean existeCita(int medicoId, LocalDate fecha, LocalTime hora, int excluirId) throws Exception {
        String sql = "SELECT COUNT(*) FROM cita WHERE medico_id = ? AND fecha = ? AND hora = ? "
                + "AND estado <> 'CANCELADA' AND id <> ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicoId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(hora));
            ps.setInt(4, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existeCitaPacienteMedicoFecha(int pacienteId, int medicoId, LocalDate fecha, int excluirId) throws Exception {
        String sql = "SELECT COUNT(*) FROM cita WHERE paciente_id = ? AND medico_id = ? AND fecha = ? "
                + "AND estado <> 'CANCELADA' AND id <> ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pacienteId);
            ps.setInt(2, medicoId);
            ps.setDate(3, Date.valueOf(fecha));
            ps.setInt(4, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existeCitaPacienteFechaHora(int pacienteId, LocalDate fecha, LocalTime hora, int excluirId) throws Exception {
        String sql = "SELECT COUNT(*) FROM cita WHERE paciente_id = ? AND fecha = ? AND hora = ? "
                + "AND estado <> 'CANCELADA' AND id <> ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pacienteId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(hora));
            ps.setInt(4, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Citas no canceladas de un médico en una fecha, sin contar la cita
     * 'excluirId' (0 = ninguna).
     */
    public int contarPorMedicoYFecha(int medicoId, LocalDate fecha, int excluirId) throws Exception {
        String sql = "SELECT COUNT(*) FROM cita WHERE medico_id = ? AND fecha = ? "
                + "AND estado <> 'CANCELADA' AND id <> ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicoId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contarPorFecha(LocalDate fecha) throws Exception {
        String sql = "SELECT COUNT(*) FROM cita WHERE fecha = ? AND estado <> 'CANCELADA'";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Cita> consultar(String sql, Object[] params) throws Exception {
        List<Cita> lista = new ArrayList<>();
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

    private Cita mapear(ResultSet rs) throws Exception {
        Paciente p = new Paciente();
        p.setId(rs.getInt("pac_id"));
        p.setPersonaId(rs.getInt("pac_persona_id"));
        p.setDni(rs.getString("dni"));
        p.setNombres(rs.getString("pac_nombres"));
        p.setApellidos(rs.getString("pac_apellidos"));

        Especialidad e = new Especialidad(rs.getInt("esp_id"), rs.getString("esp_nombre"));

        Medico m = new Medico();
        m.setId(rs.getInt("med_id"));
        m.setPersonaId(rs.getInt("med_persona_id"));
        m.setCmp(rs.getString("cmp"));
        m.setNombres(rs.getString("med_nombres"));
        m.setApellidos(rs.getString("med_apellidos"));
        m.setEspecialidad(e);

        Cita c = new Cita();
        c.setId(rs.getInt("id"));
        c.setPaciente(p);
        c.setMedico(m);
        c.setFecha(rs.getDate("fecha").toLocalDate());
        c.setHora(rs.getTime("hora").toLocalTime());
        c.setObservaciones(rs.getString("observaciones"));
        c.setEstado(rs.getString("estado"));
        return c;
    }
}
