package Interface;

import controller.CitaController;
import controller.MedicoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Especialidad;
import modelo.Franja;
import modelo.Medico;
import modelo.Preseleccion;

public class Horariosdisponibles extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CitaController citaCtrl = new CitaController();
    private final MedicoController medCtrl = new MedicoController();

    private final JComboBox<Especialidad> cboEspecialidad = new JComboBox<>();
    private final JComboBox<Object> cboMedico = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(10);
    private final JLabel lblTotal = Estilo.etiqueta("Total disponibles: -");

    private final DefaultTableModel modelo = Estilo.modelo("Hora", "Estado", "Detalle");
    private final JTable tabla = Estilo.tabla(modelo);

    private List<Franja> franjas = new ArrayList<>();
    private Medico medicoActual;
    private LocalDate fechaActual;

    public Horariosdisponibles() {
        Estilo.configurarVentana(this, "Disponibilidad de Horarios");
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtros = Estilo.formulario("DISPONIBILIDAD DE HORARIOS");
        Estilo.campo(filtros, 0, "Especialidad:", cboEspecialidad);
        Estilo.campo(filtros, 1, "Médico:", cboMedico);
        Estilo.campo(filtros, 2, "Fecha (dd/MM/yyyy):", txtFecha);
        JButton btnConsultar = Estilo.boton("Consultar");
        JButton btnSeleccionar = Estilo.boton("Seleccionar franja y registrar cita");
        Estilo.ancho(filtros, 3, Estilo.panelBotones(btnConsultar, btnSeleccionar));

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.setOpaque(false);
        pie.add(lblTotal);
        pie.add(Estilo.etiqueta("   Verde = disponible | Rojo = ocupado"));

        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        tabla.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    comp.setForeground("DISPONIBLE".equals(v) ? new Color(0, 128, 0) : new Color(190, 0, 0));
                }
                return comp;
            }
        });

        txtFecha.setText(LocalDate.now().format(FORMATO));
        cargarEspecialidades();
        cargarMedicos();

        cboEspecialidad.addActionListener(e -> cargarMedicos());
        btnConsultar.addActionListener(e -> consultar());
        txtFecha.addActionListener(e -> consultar());
        btnSeleccionar.addActionListener(e -> seleccionar());
    }

    private void cargarEspecialidades() {
        try {
            DefaultComboBoxModel<Especialidad> m = new DefaultComboBoxModel<>();
            m.addElement(new Especialidad(0, "-- Seleccione --"));
            for (Especialidad e : medCtrl.listarEspecialidades()) {
                m.addElement(e);
            }
            cboEspecialidad.setModel(m);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarMedicos() {
        try {
            DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
            m.addElement("-- Seleccione --");
            Especialidad esp = (Especialidad) cboEspecialidad.getSelectedItem();
            if (esp != null && esp.getId() > 0) {
                for (Medico med : citaCtrl.medicosPorEspecialidad(esp.getId())) {
                    m.addElement(med);
                }
            }
            cboMedico.setModel(m);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void consultar() {
        Object sel = cboMedico.getSelectedItem();
        if (!(sel instanceof Medico)) {
            Estilo.info(this, "Seleccione una especialidad y un médico");
            return;
        }
        try {
            medicoActual = (Medico) sel;
            fechaActual = LocalDate.parse(txtFecha.getText().trim(), FORMATO);
            franjas = citaCtrl.obtenerFranjas(medicoActual.getId(), fechaActual);

            modelo.setRowCount(0);
            int libres = 0;
            for (Franja f : franjas) {
                boolean libre = Franja.DISPONIBLE.equals(f.getEstado());
                if (libre) {
                    libres++;
                }
                modelo.addRow(new Object[]{f.getHora(), libre ? "DISPONIBLE" : "OCUPADO", f.getDetalle()});
            }
            lblTotal.setText(franjas.isEmpty()
                    ? "El médico no labora en esta fecha"
                    : "Total disponibles: " + libres + " de " + franjas.size() + " franjas");
            if (!franjas.isEmpty()) {
                lblTotal.setText(lblTotal.getText() + "   |   "
                        + citaCtrl.resumenCapacidad(medicoActual.getId(), fechaActual));
            }
        } catch (DateTimeParseException ex) {
            Estilo.error(this, new Exception("La fecha debe tener el formato dd/MM/yyyy"));
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= franjas.size()) {
            Estilo.info(this, "Seleccione una franja de la tabla");
            return;
        }
        Franja f = franjas.get(fila);
        if (!Franja.DISPONIBLE.equals(f.getEstado())) {
            Estilo.info(this, "Esa franja ya está ocupada");
            return;
        }
        Preseleccion.medico = medicoActual;
        Preseleccion.fecha = fechaActual;
        Preseleccion.hora = f.getHora();
        new RegistoCitas().setVisible(true);
    }
}