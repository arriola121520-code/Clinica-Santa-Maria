package controller;

import dao.UsuarioDAO;
import java.util.List;
import modelo.Sesion;
import modelo.Usuario;
import service.UsuarioService;

public class UsuarioController {

    private final UsuarioService service = new UsuarioService(new UsuarioDAO());

    public void registrar(String username, String nombre, String rol, String password) throws Exception {
        exigirAdmin();
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre(nombre);
        u.setRol(rol);
        service.registrar(u, password);
    }

    public void actualizar(int id, String nombre, String rol) throws Exception {
        exigirAdmin();
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre(nombre);
        u.setRol(rol);
        service.actualizar(u);
    }

    public void cambiarPassword(int id, String nueva) throws Exception {
        exigirAdmin();
        service.cambiarPassword(id, nueva);
    }

    public void desactivar(int id) throws Exception {
        exigirAdmin();
        service.cambiarEstado(id, false, Sesion.getUsuario().getId());
    }

    public void activar(int id) throws Exception {
        exigirAdmin();
        service.cambiarEstado(id, true, Sesion.getUsuario().getId());
    }

    public List<Usuario> listar() throws Exception {
        exigirAdmin();
        return service.listar();
    }

    private void exigirAdmin() throws Exception {
        if (!Sesion.esAdmin()) {
            throw new Exception("Solo el administrador puede gestionar usuarios");
        }
    }
}
