package clinicasantamaria;

import Interface.Estilo;
import Interface.inicioAdmi;
import javax.swing.SwingUtilities;

public class ClinicaSantaMaria {

    public static void main(String[] args) {
        Estilo.instalarTema();

        try (java.sql.Connection con = dao.Conexion.getConexion()) {
            System.out.println("Conexion OK: " + con.getCatalog());
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos:\n" + ex.getMessage(),
                    "Error de conexion", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new inicioAdmi().setVisible(true));
    }
}