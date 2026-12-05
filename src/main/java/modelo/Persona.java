package modelo;

/**
 * Datos personales comunes. Una misma persona (identificada por su DNI)
 * puede ser médico, paciente o ambos sin duplicar sus datos.
 */
public class Persona {
    private int personaId;
    private String dni;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String email;

    public int getPersonaId() { return personaId; }
    public void setPersonaId(int personaId) { this.personaId = personaId; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
