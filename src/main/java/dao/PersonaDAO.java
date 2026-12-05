package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import modelo.Persona;

public class PersonaDAO {

    /**
     * Id de la persona con ese DNI, o 0 si no existe.
     */
    public int idPorDni(Connection con, String dni) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM persona WHERE dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int idPorDni(String dni) throws Exception {
        try (Connection con = Conexion.getConexion()) {
            return idPorDni(con, dni);
        }
    }

    public Persona buscarPorDni(String dni) throws Exception {
        String sql = "SELECT dni, nombres, apellidos, telefono, email FROM persona WHERE dni = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Persona p = new Persona() {
                    }; // Instancia anónima de Persona
                    p.setDni(rs.getString("dni"));
                    p.setNombres(rs.getString("nombres"));
                    p.setApellidos(rs.getString("apellidos"));
                    p.setTelefono(rs.getString("telefono"));
                    p.setEmail(rs.getString("email"));
                    return p;
                }
            }
        }
        return null;
    }

    public int guardar(Connection con, Persona p) throws SQLException {
        int id = idPorDni(con, p.getDni());
        if (id > 0) {
            return id; // Devuelve el ID existente SIN sobrescribir nombres ni apellidos
        }
        String sql = "INSERT INTO persona (dni, nombres, apellidos, telefono, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getDni());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellidos());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void actualizar(Connection con, int personaId, Persona p) throws SQLException {
        String sql = "UPDATE persona SET dni=?, nombres=?, apellidos=?, telefono=?, email=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDni());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellidos());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getEmail());
            ps.setInt(6, personaId);
            ps.executeUpdate();
        }
    }
}
