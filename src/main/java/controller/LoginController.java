package controller;

import dao.UsuarioDAO;
import modelo.Sesion;
import modelo.Usuario;
import service.UsuarioService;

public class LoginController {

    private final UsuarioService service = new UsuarioService(new UsuarioDAO());

    /** Valida las credenciales y guarda el usuario en la sesión. */
    public Usuario login(String username, String password) throws Exception {
        Usuario u = service.login(username, password);
        Sesion.setUsuario(u);
        return u;
    }

    public void cerrarSesion() {
        Sesion.cerrar();
    }
}