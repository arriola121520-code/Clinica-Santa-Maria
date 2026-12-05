/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

//import java.awt.Desktop;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class WhatsAppUtil {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    private static final String INSTANCE_ID = "instance198058";
    private static final String TOKEN = "c98zpkqq0vk7qrya";

    public static void enviarMensaje(String telefono, String mensaje) throws Exception {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new Exception("La persona no tiene un número de celular válido de 9 dígitos.");
        }
        String numeroPeru = "51" + telefono.trim();
        String parametros = "token=" + URLEncoder.encode(TOKEN, "UTF-8")
                + "&to=" + URLEncoder.encode(numeroPeru, "UTF-8")
                + "&body=" + URLEncoder.encode(mensaje, "UTF-8");

        URL url = new URL("https://api.ultramsg.com/" + INSTANCE_ID + "/messages/chat");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(parametros.getBytes(StandardCharsets.UTF_8));
        }

        if (conn.getResponseCode() != 200) {
            throw new Exception("No se pudo enviar el WhatsApp. Código HTTP: " + conn.getResponseCode());
        }
    }

    /**
     * 1. Confirmación de cita para el Paciente
     */
    public static void confirmarCitaPaciente(String telefonoPaciente, String nombrePaciente,
            String nombreMedico, String especialidad,
            LocalDate fecha, LocalTime hora) throws Exception {
        String msg = "Hola *" + nombrePaciente + "*, le saludamos de *Clínica Santa María*.\n"
                + "Su cita médica ha sido confirmada con los siguientes detalles:\n\n"
                + "• *Especialidad:* " + especialidad + "\n"
                + "• *Médico:* Dr(a). " + nombreMedico + "\n"
                + "• *Fecha:* " + fecha.format(FORMATO_FECHA) + "\n"
                + "• *Hora:* " + hora.toString() + "\n\n"
                + "Por favor, presentarse 15 minutos antes con su DNI. ¡Lo esperamos!";

        enviarMensaje(telefonoPaciente, msg);
    }

    /**
     * 2. Solicitud de reemplazo para un Médico colega
     */
    public static void solicitarReemplazoMedico(String telefonoReemplazo, String nombreReemplazo,
            String nombreColegaEnfermo, String especialidad,
            LocalDate fecha, String turnoHorario) throws Exception {
        String msg = "Estimado(a) *Dr(a). " + nombreReemplazo + "*, le saludamos de Administración de *Clínica Santa María*.\n\n"
                + "El colega *Dr(a). " + nombreColegaEnfermo + "* (" + especialidad + ") reportó un problema de salud y no podrá cubrir su turno.\n"
                + "¿Tendría disponibilidad para reemplazarlo en el siguiente horario?\n\n"
                + "• *Fecha:* " + fecha.format(FORMATO_FECHA) + "\n"
                + "• *Turno a cubrir:* " + turnoHorario + "\n\n"
                + "Agradecemos su pronta confirmación por este medio.";

        enviarMensaje(telefonoReemplazo, msg);
    }
}
