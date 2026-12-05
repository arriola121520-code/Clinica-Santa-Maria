package modelo;

public class Sesion {
    private static Usuario usuario;

    private Sesion() {}

    public static Usuario getUsuario() { return usuario; }
    public static void setUsuario(Usuario u) { usuario = u; }
    public static void cerrar() { usuario = null; }
    public static boolean esAdmin() {
        return usuario != null && "ADMIN".equals(usuario.getRol());
    }
}