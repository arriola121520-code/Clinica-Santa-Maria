package Interface;

import controller.CitaController;
import controller.MedicoController;
import controller.PacienteController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.LocalTime;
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
import javax.swing.table.DefaultTableModel;
import modelo.Cita;
import modelo.Especialidad;
import modelo.Franja;
import modelo.Medico;
import modelo.Paciente;
import modelo.Preseleccion;

public class RegistoCitas extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CitaController citaCtrl = new CitaController();
    private final MedicoController medCtrl = new MedicoController();
    private final PacienteController pacCtrl = new PacienteController();

    private final JTextField txtDniPaciente = new JTextField(10);
    private final JLabel lblPaciente = Estilo.etiqueta("(ingrese el DNI)");
    private final JLabel lblCapacidad = Estilo.etiqueta("");
    private final JComboBox<Especialidad> cboEspecialidad = new JComboBox<>();
    private final JComboBox<Object> cboMedico = new JComboBox<>();
    private final JComboBox<String> cboHora = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(12);
    private final JTextField txtObservaciones = new JTextField(30);
    private final JTextField txtBuscar = new JTextField(20);

    private final DefaultTableModel modelo
            = Estilo.modelo("ID", "Paciente", "Médico", "Fecha", "Hora", "Estado");
    private final JTable tabla = Estilo.tabla(modelo);

    private List<Cita> citas = new ArrayList<>();
    private int idSeleccionado = 0;
    private boolean cargando = false;

    public RegistoCitas() {
        Estilo.configurarVentana(this, "Registro de Cita Médica");
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);

        cboHora.setPrototypeDisplayValue("00:00   ");
        txtFecha.setText(LocalDate.now().format(FORMATO));
        cargarEspecialidades();
        cargarMedicos();
        cargarTabla(null);
        aplicarPreseleccion();

        txtDniPaciente.addActionListener(e -> mostrarPaciente());
        txtDniPaciente.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!txtDniPaciente.getText().trim().isEmpty()) {
                    mostrarPaciente();
                }
            }
        });
        cboEspecialidad.addActionListener(e -> {
            if (!cargando) {
                cargarMedicos();
            }
        });
        cboMedico.addActionListener(e -> {
            if (!cargando) {
                cargarHoras(null);
            }
        });
        txtFecha.addActionListener(e -> {
            if (!cargando) {
                cargarHoras(null);
            }
        });
        txtFecha.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!cargando) {
                    cargarHoras(null);
                }
            }
        });
    }

    private JPanel crearFormulario() {
        JPanel f = Estilo.formulario("REGISTRO DE CITA");
        JPanel pPac = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pPac.setOpaque(false);
        pPac.add(txtDniPaciente);
        lblPaciente.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0));
        pPac.add(lblPaciente);
        Estilo.campo(f, 0, "Paciente (DNI):", pPac);
        Estilo.campo(f, 1, "Especialidad:", cboEspecialidad);
        Estilo.campo(f, 2, "Médico:", cboMedico);
        Estilo.campo(f, 3, "Fecha (dd/MM/yyyy):", txtFecha);
        JPanel pHora = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pHora.setOpaque(false);
        pHora.add(cboHora);
        lblCapacidad.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0));
        pHora.add(lblCapacidad);
        Estilo.campo(f, 4, "Hora:", pHora);
        Estilo.campo(f, 5, "Observaciones:", txtObservaciones);

        JButton btnRegistrar = Estilo.boton("Registrar cita");
        JButton btnModificar = Estilo.boton("Modificar");
        JButton btnAtendida = Estilo.boton("Marcar atendida");
        JButton btnCancelar = Estilo.boton("Cancelar cita");
        JButton btnLimpiar = Estilo.boton("Limpiar");
        Estilo.ancho(f, 6, Estilo.panelBotones(btnRegistrar, btnModificar, btnAtendida,
                btnCancelar, btnLimpiar));

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnAtendida.addActionListener(e -> marcarAtendida());
        btnCancelar.addActionListener(e -> cancelarCita());
        btnLimpiar.addActionListener(e -> limpiar());
        return f;
    }

    private JPanel crearTabla() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JButton btnBuscar = Estilo.boton("Buscar");
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busqueda.setOpaque(false);
        busqueda.add(Estilo.etiqueta("CITAS REGISTRADAS - Buscar:"));
        busqueda.add(txtBuscar);
        busqueda.add(btnBuscar);

        p.add(busqueda, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText()));
        txtBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText()));
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDesdeTabla();
            }
        });
        return p;
    }

    // ---------- Combos ----------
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
            cargarHoras(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    /**
     * Horas libres del médico en la fecha. 'incluir' conserva la hora de la
     * cita que se edita.
     */
    private void cargarHoras(LocalTime incluir) {
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        lblCapacidad.setText("");
        try {
            Object sel = cboMedico.getSelectedItem();
            LocalDate fecha = leerFechaSilencioso();
            if (sel instanceof Medico && fecha != null) {
                lblCapacidad.setText(citaCtrl.resumenCapacidad(((Medico) sel).getId(), fecha));
                for (Franja f : citaCtrl.obtenerFranjas(((Medico) sel).getId(), fecha)) {
                    if (Franja.DISPONIBLE.equals(f.getEstado()) || f.getHora().equals(incluir)) {
                        m.addElement(f.getHora().toString());
                    }
                }
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
        cboHora.setModel(m);
    }

    // ---------- Tabla ----------
    private void cargarTabla(String filtro) {
        try {
            String f = filtro == null ? "" : filtro.trim().toLowerCase();
            citas = new ArrayList<>();
            modelo.setRowCount(0);
            for (Cita c : citaCtrl.listar()) {
                String texto = (c.getPaciente().getNombreCompleto() + " " + c.getPaciente().getDni()
                        + " " + c.getMedico().getNombreCompleto()).toLowerCase();
                if (f.isEmpty() || texto.contains(f)) {
                    citas.add(c);
                    modelo.addRow(new Object[]{c.getId(), c.getPaciente().getNombreCompleto(),
                        c.getMedico().getNombreCompleto(), c.getFecha().format(FORMATO),
                        c.getHora(), c.getEstado()});
                }
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= citas.size()) {
            return;
        }
        Cita c = citas.get(fila);
        idSeleccionado = c.getId();
        cargando = true;
        try {
            txtDniPaciente.setText(c.getPaciente().getDni());
            mostrarPaciente();
            seleccionarEspecialidad(c.getMedico().getEspecialidad().getId());
            cargarMedicos();
            seleccionarMedico(c.getMedico().getId());
            txtFecha.setText(c.getFecha().format(FORMATO));
            cargarHoras(c.getHora());
            cboHora.setSelectedItem(c.getHora().toString());
            txtObservaciones.setText(c.getObservaciones());
        } finally {
            cargando = false;
        }
    }

    private void seleccionarEspecialidad(int id) {
        for (int i = 0; i < cboEspecialidad.getItemCount(); i++) {
            if (cboEspecialidad.getItemAt(i).getId() == id) {
                cboEspecialidad.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarMedico(int id) {
        for (int i = 0; i < cboMedico.getItemCount(); i++) {
            Object o = cboMedico.getItemAt(i);
            if (o instanceof Medico && ((Medico) o).getId() == id) {
                cboMedico.setSelectedIndex(i);
                return;
            }
        }
    }

    // ---------- Acciones ----------

    /*private void registrar() {
        try {
            citaCtrl.registrar(pacienteElegido(), medicoElegido(), leerFecha(),
                    horaElegida(), txtObservaciones.getText());
            Estilo.info(this, "Cita registrada correctamente");
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }*/
    //Utilizando de manera directa el wsp
    private void registrar() {
        try {
            Paciente pac = pacienteElegido();
            Medico med = medicoElegido();
            LocalDate fecha = leerFecha();
            LocalTime hora = horaElegida();

            citaCtrl.registrar(pac, med, fecha, hora, txtObservaciones.getText());
            Estilo.info(this, "Cita registrada correctamente");

            // Preguntar si desea abrir WhatsApp Web para enviar la confirmación
            /*if (pac.getTelefono() != null && !pac.getTelefono().trim().isEmpty()) {
                if (Estilo.confirmar(this, "¿Enviar confirmación de cita por WhatsApp al paciente (" + pac.getTelefono() + ")?")) {
                    util.WhatsAppUtil.confirmarCitaPaciente(
                            pac.getTelefono(),
                            pac.getNombreCompleto(),
                            med.getNombreCompleto(),
                            med.getEspecialidad().getNombre(),
                            fecha,
                            hora
                    );
                }
            }*/
            if (pac.getTelefono() != null && !pac.getTelefono().trim().isEmpty()) {
                if (Estilo.confirmar(this, "¿Enviar confirmación de cita por WhatsApp al paciente (" + pac.getTelefono() + ")?")) {
                    new Thread(() -> {
                        try {
                            util.WhatsAppUtil.confirmarCitaPaciente(
                                    pac.getTelefono(),
                                    pac.getNombreCompleto(),
                                    med.getNombreCompleto(),
                                    med.getEspecialidad().getNombre(),
                                    fecha,
                                    hora
                            );
                            javax.swing.SwingUtilities.invokeLater(()
                                    -> Estilo.info(this, "Mensaje de WhatsApp enviado correctamente."));
                        } catch (Exception ex) {
                            javax.swing.SwingUtilities.invokeLater(() -> Estilo.error(this, ex));
                        }
                    }).start();
                }
            }

            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void modificar() {
        if (idSeleccionado <= 0) {
            Estilo.info(this, "Seleccione una cita de la tabla");
            return;
        }
        try {
            citaCtrl.modificar(idSeleccionado, pacienteElegido(), medicoElegido(), leerFecha(),
                    horaElegida(), txtObservaciones.getText());
            Estilo.info(this, "Cita modificada correctamente");
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cancelarCita() {
        if (idSeleccionado <= 0) {
            Estilo.info(this, "Seleccione una cita de la tabla");
            return;
        }
        if (!Estilo.confirmar(this, "¿Cancelar esta cita?")) {
            return;
        }
        try {
            citaCtrl.cancelar(idSeleccionado);
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void marcarAtendida() {
        if (idSeleccionado <= 0) {
            Estilo.info(this, "Seleccione una cita de la tabla");
            return;
        }
        try {
            citaCtrl.marcarAtendida(idSeleccionado);
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        cargando = true;
        txtDniPaciente.setText("");
        lblPaciente.setText("(ingrese el DNI)");
        cboEspecialidad.setSelectedIndex(0);
        cargando = false;
        cargarMedicos();
        txtFecha.setText(LocalDate.now().format(FORMATO));
        txtObservaciones.setText("");
        tabla.clearSelection();
    }

    /**
     * Si se llegó desde la ventana de Horarios, carga médico, fecha y hora
     * elegidos.
     */
    private void aplicarPreseleccion() {
        if (Preseleccion.medico == null) {
            return;
        }
        cargando = true;
        try {
            Medico m = Preseleccion.medico;
            seleccionarEspecialidad(m.getEspecialidad().getId());
            cargarMedicos();
            seleccionarMedico(m.getId());
            txtFecha.setText(Preseleccion.fecha.format(FORMATO));
            cargarHoras(null);
            cboHora.setSelectedItem(Preseleccion.hora.toString());
        } finally {
            cargando = false;
            Preseleccion.limpiar();
        }
    }

    // ---------- Lectura de campos ----------
    private Paciente pacienteElegido() throws Exception {
        Paciente p = pacCtrl.buscarPorDni(txtDniPaciente.getText());
        if (p == null || !p.isEstado()) {
            throw new Exception("No existe un paciente activo con ese DNI");
        }
        return p;
    }

    private void mostrarPaciente() {
        try {
            Paciente p = pacCtrl.buscarPorDni(txtDniPaciente.getText());
            lblPaciente.setText(p != null && p.isEstado() ? p.getNombreCompleto() : "Paciente no registrado");
        } catch (Exception ex) {
            lblPaciente.setText("DNI inválido (8 dígitos)");
        }
    }

    private Medico medicoElegido() {
        Object o = cboMedico.getSelectedItem();
        return o instanceof Medico ? (Medico) o : null;
    }

    private LocalTime horaElegida() {
        Object o = cboHora.getSelectedItem();
        return o == null ? null : LocalTime.parse(o.toString());
    }

    private LocalDate leerFecha() throws Exception {
        try {
            return LocalDate.parse(txtFecha.getText().trim(), FORMATO);
        } catch (DateTimeParseException ex) {
            throw new Exception("La fecha debe tener el formato dd/MM/yyyy (ej. 05/11/2026)");
        }
    }

    private LocalDate leerFechaSilencioso() {
        try {
            return LocalDate.parse(txtFecha.getText().trim(), FORMATO);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
