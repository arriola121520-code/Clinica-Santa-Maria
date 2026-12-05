package service;

import dao.UsuarioDAO;
import java.util.List;
import java.util.regex.Pattern;
import modelo.Usuario;

public class UsuarioService {

    private static final Pattern PATRON_USERNAME = Pattern.compile("^[A-Za-z0-9_.]{4,30}$");
    private static final int LONGITUD_MIN_PASSWORD = 6;

    private final UsuarioDAO usuarioDAO;

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Ingrese el usuario");
        }
        if (password == null || password.isEmpty()) {
            throw new Exception("Ingrese la contraseña");
        }
        Usuario u = usuarioDAO.buscarPorUsername(username.trim());
        if (u == null || !u.isEstado() || !PasswordUtil.verificar(password, u.getPassword())) {
            throw new Exception("Usuario o contraseña incorrectos");
        }
        // Migración: si estaba en texto plano, se guarda cifrada
        if (!PasswordUtil.esHash(u.getPassword())) {
            usuarioDAO.actualizarPassword(u.getId(), PasswordUtil.hash(password));
        }
        return u;
    }

    public void registrar(Usuario u, String password) throws Exception {
        if (u == null) {
            throw new Exception("El usuario no puede ser nulo");
        }
        if (u.getUsername() == null || !PATRON_USERNAME.matcher(u.getUsername().trim()).matches()) {
            throw new Exception("El usuario debe tener entre 4 y 30 caracteres (letras, números, _ o .)");
        }
        validarNombreYRol(u);
        validarPassword(password);

        u.setUsername(u.getUsername().trim());
        if (usuarioDAO.buscarPorUsername(u.getUsername()) != null) {
            throw new Exception("Ya existe el usuario " + u.getUsername());
        }
        u.setPassword(PasswordUtil.hash(password));
        u.setEstado(true);
        usuarioDAO.crear(u);
    }

    public void actualizar(Usuario u) throws Exception {
        if (u == null || u.getId() <= 0) {
            throw new Exception("Seleccione un usuario");
        }
        validarNombreYRol(u);

        Usuario actual = buscarPorId(u.getId());
        if ("ADMIN".equals(actual.getRol()) && !"ADMIN".equals(u.getRol())
                && actual.isEstado() && usuarioDAO.contarAdminsActivos() <= 1) {
            throw new Exception("Debe quedar al menos un administrador activo");
        }
        usuarioDAO.actualizar(u);
    }

    public void cambiarPassword(int id, String nueva) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione un usuario");
        }
        validarPassword(nueva);
        usuarioDAO.actualizarPassword(id, PasswordUtil.hash(nueva));
    }

    /** idSesion = id del usuario que está logueado (no puede desactivarse a sí mismo). */
    public void cambiarEstado(int id, boolean estado, int idSesion) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione un usuario");
        }
        if (!estado) {
            if (id == idSesion) {
                throw new Exception("No puede desactivar su propio usuario");
            }
            Usuario actual = buscarPorId(id);
            if ("ADMIN".equals(actual.getRol()) && actual.isEstado()
                    && usuarioDAO.contarAdminsActivos() <= 1) {
                throw new Exception("Debe quedar al menos un administrador activo");
            }
        }
        usuarioDAO.cambiarEstado(id, estado);
    }

    public List<Usuario> listar() throws Exception {
        return usuarioDAO.listar();
    }

    private Usuario buscarPorId(int id) throws Exception {
        for (Usuario u : usuarioDAO.listar()) {
            if (u.getId() == id) {
                return u;
            }
        }
        throw new Exception("El usuario no existe");
    }

    private void validarNombreYRol(Usuario u) throws Exception {
        if (u.getNombre() == null || u.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre es obligatorio");
        }
        if (!"ADMIN".equals(u.getRol()) && !"RECEPCIONISTA".equals(u.getRol())) {
            throw new Exception("Seleccione un rol válido");
        }
        u.setNombre(u.getNombre().trim());
    }

    private void validarPassword(String password) throws Exception {
        if (password == null || password.length() < LONGITUD_MIN_PASSWORD) {
            throw new Exception("La contraseña debe tener al menos " + LONGITUD_MIN_PASSWORD + " caracteres");
        }
    }
}