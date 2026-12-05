/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;

public class BackupUtil {

    // Ruta por defecto de XAMPP en Windows
    private static final String RUTA_MYSQL_BIN = "C:\\xampp\\mysql\\bin\\";
    private static final String DB_NAME = "clinica";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; //  vacío si root no tiene clave

    /**
     * Genera un respaldo .sql eligiendo la ubicación con JFileChooser
     */
    public static String generarBackup(JFrame ventanaPadre) throws Exception {
        File exeDump = new File(RUTA_MYSQL_BIN + "mysqldump.exe");
        if (!exeDump.exists()) {
            throw new Exception("No se encontró mysqldump.exe en " + RUTA_MYSQL_BIN + ".\nEsta opción debe ejecutarse en el servidor XAMPP.");
        }

        String fechaHora = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar Respaldo de Base de Datos");
        chooser.setSelectedFile(new File("Backup_Clinica_" + fechaHora + ".sql"));
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos SQL (*.sql)", "sql"));

        if (chooser.showSaveDialog(ventanaPadre) != JFileChooser.APPROVE_OPTION) {
            return null; // El usuario canceló
        }

        File archivoDestino = chooser.getSelectedFile();
        if (!archivoDestino.getName().toLowerCase().endsWith(".sql")) {
            archivoDestino = new File(archivoDestino.getAbsolutePath() + ".sql");
        }

        ProcessBuilder pb;
        if (DB_PASS.isEmpty()) {
            pb = new ProcessBuilder(
                    exeDump.getAbsolutePath(),
                    "-u" + DB_USER,
                    "--databases", DB_NAME,
                    "--routines", "--triggers",
                    "-r", archivoDestino.getAbsolutePath()
            );
        } else {
            pb = new ProcessBuilder(
                    exeDump.getAbsolutePath(),
                    "-u" + DB_USER,
                    "-p" + DB_PASS,
                    "--databases", DB_NAME,
                    "--routines", "--triggers",
                    "-r", archivoDestino.getAbsolutePath()
            );
        }

        Process proceso = pb.start();
        int codigoSalida = proceso.waitFor();

        if (codigoSalida != 0) {
            throw new Exception("Error al generar el respaldo. Código de salida: " + codigoSalida);
        }

        return archivoDestino.getAbsolutePath();
    }

    /**
     * Restaura un archivo .sql seleccionado por el usuario
     */
    public static boolean restaurarBackup(JFrame ventanaPadre) throws Exception {
        File exeMysql = new File(RUTA_MYSQL_BIN + "mysql.exe");
        if (!exeMysql.exists()) {
            throw new Exception("No se encontró mysql.exe en " + RUTA_MYSQL_BIN);
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar Archivo de Respaldo (.sql)");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos SQL (*.sql)", "sql"));

        if (chooser.showOpenDialog(ventanaPadre) != JFileChooser.APPROVE_OPTION) {
            return false;
        }

        File archivoSql = chooser.getSelectedFile();

        ProcessBuilder pb;
        if (DB_PASS.isEmpty()) {
            pb = new ProcessBuilder(exeMysql.getAbsolutePath(), "-u" + DB_USER, DB_NAME);
        } else {
            pb = new ProcessBuilder(exeMysql.getAbsolutePath(), "-u" + DB_USER, "-p" + DB_PASS, DB_NAME);
        }

        pb.redirectInput(archivoSql);
        Process proceso = pb.start();
        int codigoSalida = proceso.waitFor();

        if (codigoSalida != 0) {
            throw new Exception("Error al restaurar la base de datos. Código: " + codigoSalida);
        }

        return true;

    }
}
