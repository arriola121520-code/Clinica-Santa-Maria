package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import modelo.Horario;

public class HorarioDAO {

    private static final String BASE =
        "SELECT id, medico_id, dia_semana, hora_inicio, hora_fin FROM horario ";

    public List<Horario> listarPorMedicoYDia(int medicoId, int diaSemana) throws Exception {
        List<Horario> lista = new ArrayList<>();
        String sql = BASE + "WHERE medico_id = ? AND dia_semana = ? ORDER BY hora_inicio";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicoId);
            ps.setInt(2, diaSemana);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Horario> listarPorMedico(int medicoId) throws Exception {
        List<Horario> lista = new ArrayList<>();
        String sql = BASE + "WHERE medico_id = ? ORDER BY dia_semana, hora_inicio";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public void crear(Horario h) throws Exception {
        String sql = "INSERT INTO horario (medico_id, dia_semana, hora_inicio, hora_fin) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, h.getMedicoId());
            ps.setInt(2, h.getDiaSemana());
            ps.setTime(3, Time.valueOf(h.getHoraInicio()));
            ps.setTime(4, Time.valueOf(h.getHoraFin()));
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM horario WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Horario mapear(ResultSet rs) throws Exception {
        Horario h = new Horario();
        h.setId(rs.getInt("id"));
        h.setMedicoId(rs.getInt("medico_id"));
        h.setDiaSemana(rs.getInt("dia_semana"));
        h.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        h.setHoraFin(rs.getTime("hora_fin").toLocalTime());
        return h;
    }
}