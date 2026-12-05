package Interface;

import controller.CitaController;
import controller.MedicoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Cita;
import modelo.Especialidad;
import modelo.Medico;

public class ReporteCITA extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CitaController citaCtrl = new CitaController();
    private final MedicoController medCtrl = new MedicoController();

    private final JTextField txtDesde = new JTextField(10);
    private final JTextField txtHasta = new JTextField(10);
    private final JComboBox<Object> cboMedico = new JComboBox<>();
    private final JComboBox<Especialidad> cboEspecialidad = new JComboBox<>();
    private final JLabel lblTotal = Estilo.etiqueta("Total citas: 0");
    private final JLabel lblAtendidas = Estilo.etiqueta("Atendidas: 0");
    private final JLabel lblCanceladas = Estilo.etiqueta("Canceladas: 0");

    private final DefaultTableModel modelo =
            Estilo.modelo("Fecha", "Hora", "Paciente", "Médico", "Especialidad", "Estado");
    private final JTable tabla = Estilo.tabla(modelo);

    private List<Cita> resultado = new ArrayList<>();

    public ReporteCITA() {
        Estilo.configurarVentana(this, "Generación de Reportes");
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtros = Estilo.formulario("FILTROS - Reporte de citas por rango de fechas");
        Estilo.campo(filtros, 0, "Desde (dd/MM/yyyy):", txtDesde);
        Estilo.campo(filtros, 1, "Hasta (dd/MM/yyyy):", txtHasta);
        Estilo.campo(filtros, 2, "Médico (opcional):", cboMedico);
        Estilo.campo(filtros, 3, "Especialidad (opcional):", cboEspecialidad);
        JButton btnGenerar = Estilo.boton("Generar reporte");
        JButton btnImprimir = Estilo.boton("Imprimir / PDF");
        JButton btnExportar = Estilo.boton("Exportar a Excel (.csv)");
        Estilo.ancho(filtros, 4, Estilo.panelBotones(btnGenerar, btnImprimir, btnExportar));

        JPanel totales = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
        totales.setOpaque(false);
        totales.add(lblTotal);
        totales.add(lblAtendidas);
        totales.add(lblCanceladas);

        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(totales, BorderLayout.SOUTH);

        LocalDate hoy = LocalDate.now();
        txtDesde.setText(hoy.withDayOfMonth(1).format(FORMATO));
        txtHasta.setText(hoy.withDayOfMonth(hoy.lengthOfMonth()).format(FORMATO));
        cargarCombos();

        btnGenerar.addActionListener(e -> generar());
        btnImprimir.addActionListener(e -> imprimir());
        btnExportar.addActionListener(e -> exportarCsv());
    }

    private void cargarCombos() {
        try {
            DefaultComboBoxModel<Especialidad> me = new DefaultComboBoxModel<>();
            me.addElement(new Especialidad(0, "Todas las esp."));
            for (Especialidad e : medCtrl.listarEspecialidades()) {
                me.addElement(e);
            }
            cboEspecialidad.setModel(me);

            DefaultComboBoxModel<Object> mm = new DefaultComboBoxModel<>();
            mm.addElement("Todos los médicos");
            for (Medico m : medCtrl.listar()) {
                mm.addElement(m);
            }
            cboMedico.setModel(mm);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void generar() {
        try {
            LocalDate desde = LocalDate.parse(txtDesde.getText().trim(), FORMATO);
            LocalDate hasta = LocalDate.parse(txtHasta.getText().trim(), FORMATO);

            Object m = cboMedico.getSelectedItem();
            int medicoId = (m instanceof Medico) ? ((Medico) m).getId() : 0;
            Especialidad esp = (Especialidad) cboEspecialidad.getSelectedItem();
            int espId = esp != null ? esp.getId() : 0;

            resultado = citaCtrl.reporte(desde, hasta, medicoId, espId);

            modelo.setRowCount(0);
            int atendidas = 0;
            int canceladas = 0;
            for (Cita c : resultado) {
                if ("ATENDIDA".equals(c.getEstado())) atendidas++;
                if ("CANCELADA".equals(c.getEstado())) canceladas++;
                modelo.addRow(new Object[]{c.getFecha().format(FORMATO), c.getHora(),
                    c.getPaciente().getNombreCompleto(), c.getMedico().getNombreCompleto(),
                    c.getMedico().getEspecialidad().getNombre(), c.getEstado()});
            }
            lblTotal.setText("Total citas: " + resultado.size());
            lblAtendidas.setText("Atendidas: " + atendidas);
            lblCanceladas.setText("Canceladas: " + canceladas);
        } catch (DateTimeParseException ex) {
            Estilo.error(this, new Exception("Las fechas deben tener el formato dd/MM/yyyy"));
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void imprimir() {
        if (resultado.isEmpty()) {
            Estilo.info(this, "Primero genere el reporte");
            return;
        }
        try {
            MessageFormat encabezado = new MessageFormat("CLÍNICA SANTA MARÍA - Reporte de citas "
                    + txtDesde.getText() + " al " + txtHasta.getText());
            MessageFormat pie = new MessageFormat("Página {0}");
            tabla.print(JTable.PrintMode.FIT_WIDTH, encabezado, pie);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void exportarCsv() {
        if (resultado.isEmpty()) {
            Estilo.info(this, "Primero genere el reporte");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("reporte_citas.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                Files.newOutputStream(archivo.toPath()), StandardCharsets.UTF_8))) {
            pw.print('\uFEFF');   // para que Excel lea bien las tildes
            pw.println("Fecha;Hora;Paciente;Médico;Especialidad;Estado");
            for (Cita c : resultado) {
                pw.println(c.getFecha().format(FORMATO) + ";" + c.getHora() + ";"
                        + c.getPaciente().getNombreCompleto() + ";" + c.getMedico().getNombreCompleto() + ";"
                        + c.getMedico().getEspecialidad().getNombre() + ";" + c.getEstado());
            }
            Estilo.info(this, "Reporte exportado en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }
}