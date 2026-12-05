package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import modelo.Especialidad;

public class EspecialidadDAO {

    public List<Especialidad> listar() throws Exception {
        List<Especialidad> lista = new ArrayList<>();
        String sql = "SELECT id, nombre FROM especialidad ORDER BY nombre";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especialidad(rs.getInt("id"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    public Especialidad buscarPorNombre(String nombre) throws Exception {
        String sql = "SELECT id, nombre FROM especialidad WHERE nombre = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Especialidad(rs.getInt("id"), rs.getString("nombre")) : null;
            }
        }
    }

    public void crear(Especialidad e) throws Exception {
        String sql = "INSERT INTO especialidad (nombre) VALUES (?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.executeUpdate();
        }
    }

    public void actualizar(Especialidad e) throws Exception {
        String sql = "UPDATE especialidad SET nombre = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM especialidad WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int contarMedicos(int especialidadId) throws Exception {
        String sql = "SELECT COUNT(*) FROM medico WHERE especialidad_id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, especialidadId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contar() throws Exception {
        String sql = "SELECT COUNT(*) FROM especialidad";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}