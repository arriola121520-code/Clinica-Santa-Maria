package Interface;

import controller.EspecialidadController;
import controller.MedicoController;
import java.awt.BorderLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.Duration;
import java.time.LocalTime;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Especialidad;
import modelo.Horario;
import modelo.Medico;

public class gestionMedicos extends JFrame {

    private final MedicoController medCtrl = new MedicoController();
    private final EspecialidadController espCtrl = new EspecialidadController();

    // ----- Médicos -----
    private final JTextField txtDni = new JTextField(20);
    private final JTextField txtCmp = new JTextField(20);
    private final JTextField txtNombres = new JTextField(20);
    private final JTextField txtApellidos = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JComboBox<Especialidad> cboEspecialidad = new JComboBox<>();
    private final DefaultTableModel modMedicos
            = Estilo.modelo("CMP", "DNI", "Nombres", "Apellidos", "Especialidad");
    private final JTable tblMedicos = Estilo.tabla(modMedicos);
    private List<Medico> medicos = new ArrayList<>();
    private String cmpSeleccionado = null;
    private final JButton btnGuardarMed = Estilo.boton("Guardar");
    private final JButton btnEditarMed = Estilo.boton("Editar");
    private final JButton btnEliminarMed = Estilo.boton("Eliminar");
    private final JButton btnNuevoMed = Estilo.boton("Nuevo");
    //Para cambio de doctor
    private final JButton btnReemplazo = Estilo.boton("Pedir Reemplazo");

    // ----- Especialidades -----
    private final JTextField txtEspecialidad = new JTextField(25);
    private final DefaultTableModel modEsp = Estilo.modelo("ID", "Nombre");
    private final JTable tblEsp = Estilo.tabla(modEsp);
    private List<Especialidad> especialidades = new ArrayList<>();
    private int idEsp = 0;

    // ----- Horarios -----
    private final JComboBox<Object> cboMedHorario = new JComboBox<>();
    private final JComboBox<String> cboDia = new JComboBox<>(
            new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"});
    private final JTextField txtHoraInicio = new JTextField("10:00", 8);
    private final JTextField txtHoraFin = new JTextField("14:00", 8);
    private final JLabel lblCuposCalculados = Estilo.etiqueta("Citas posibles en este turno: 8 citas (30 min c/u)");
    private final DefaultTableModel modHorarios
            = Estilo.modelo("ID", "Día", "Hora Inicio", "Hora Fin", "Citas (30 min)");
    private final JTable tblHorarios = Estilo.tabla(modHorarios);
    private List<Horario> horariosMedico = new ArrayList<>();
    private int idHorarioSel = 0;

    public gestionMedicos() {
        Estilo.configurarVentana(this, "Gestión de Médicos, Especialidades y Horarios");
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Estilo.NEGRITA);
        tabs.addTab("Médicos", panelMedicos());
        tabs.addTab("Especialidades", panelEspecialidades());
        tabs.addTab("Horarios", panelHorarios());
        add(tabs, BorderLayout.CENTER);

        cargarEspecialidades();
        cargarMedicos();
        actualizarBotonesMedico(false);
    }

    // =================== PESTAÑA MÉDICOS ===================
    private JPanel panelMedicos() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel f = Estilo.formulario("DATOS DEL MÉDICO");
        Estilo.campo(f, 0, "DNI (8 dígitos):", txtDni);
        Estilo.campo(f, 1, "CMP (CMP-12345):", txtCmp);
        Estilo.campo(f, 2, "Nombres:", txtNombres);
        Estilo.campo(f, 3, "Apellidos:", txtApellidos);
        Estilo.campo(f, 4, "Especialidad:", cboEspecialidad);
        Estilo.campo(f, 5, "Teléfono:", txtTelefono);
        Estilo.campo(f, 6, "Email:", txtEmail);
        Estilo.ancho(f, 7, Estilo.panelBotones(btnGuardarMed, btnEditarMed, btnEliminarMed, btnNuevoMed, btnReemplazo));


        p.add(f, BorderLayout.NORTH);
        p.add(new JScrollPane(tblMedicos), BorderLayout.CENTER);

        btnGuardarMed.addActionListener(e -> guardarMedico());
        btnEditarMed.addActionListener(e -> editarMedico());
        btnEliminarMed.addActionListener(e -> eliminarMedico());
        btnNuevoMed.addActionListener(e -> limpiarMedico());
        btnReemplazo.addActionListener(e -> solicitarReemplazoColega());
        tblMedicos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarMedicoDesdeTabla();
            }
        });
        return p;
    }

    private void cargarEspecialidades() {
        try {
            especialidades = espCtrl.listar();

            DefaultComboBoxModel<Especialidad> model = new DefaultComboBoxModel<>();
            model.addElement(new Especialidad(0, "-- Seleccione --"));
            for (Especialidad e : especialidades) {
                model.addElement(e);
            }
            cboEspecialidad.setModel(model);

            modEsp.setRowCount(0);
            for (Especialidad e : especialidades) {
                modEsp.addRow(new Object[]{e.getId(), e.getNombre()});
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarMedicos() {
        try {
            medicos = medCtrl.listar();
            modMedicos.setRowCount(0);

            DefaultComboBoxModel<Object> modelHor = new DefaultComboBoxModel<>();
            modelHor.addElement("-- Seleccione un médico --");

            for (Medico m : medicos) {
                modMedicos.addRow(new Object[]{
                    m.getCmp(), m.getDni(), m.getNombres(), m.getApellidos(), m.getEspecialidad().getNombre()
                });
                modelHor.addElement(m);
            }
            cboMedHorario.setModel(modelHor);
            modHorarios.setRowCount(0);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarMedicoDesdeTabla() {
        int fila = tblMedicos.getSelectedRow();
        if (fila < 0 || fila >= medicos.size()) {
            return;
        }
        Medico m = medicos.get(fila);
        cmpSeleccionado = m.getCmp();
        txtDni.setText(m.getDni());
        txtCmp.setText(m.getCmp());
        txtNombres.setText(m.getNombres());
        txtApellidos.setText(m.getApellidos());
        txtTelefono.setText(m.getTelefono());
        txtEmail.setText(m.getEmail());
        for (int i = 0; i < cboEspecialidad.getItemCount(); i++) {
            if (cboEspecialidad.getItemAt(i).getId() == m.getEspecialidad().getId()) {
                cboEspecialidad.setSelectedIndex(i);
                break;
            }
        }
        actualizarBotonesMedico(true);
    }

    private void guardarMedico() {
        try {
            medCtrl.guardar(txtDni.getText(), txtCmp.getText(), txtNombres.getText(), txtApellidos.getText(),
                    (Especialidad) cboEspecialidad.getSelectedItem(),
                    txtTelefono.getText(), txtEmail.getText());
            Estilo.info(this, "Médico registrado correctamente. Ahora puede asignarle horarios en la pestaña 'Horarios'.");
            limpiarMedico();
            cargarMedicos();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void editarMedico() {
        if (cmpSeleccionado == null) {
            Estilo.info(this, "Seleccione un médico de la tabla");
            return;
        }
        try {
            medCtrl.editar(cmpSeleccionado, txtDni.getText(), txtCmp.getText(), txtNombres.getText(),
                    txtApellidos.getText(), (Especialidad) cboEspecialidad.getSelectedItem(),
                    txtTelefono.getText(), txtEmail.getText());
            Estilo.info(this, "Médico actualizado correctamente");
            limpiarMedico();
            cargarMedicos();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void eliminarMedico() {
        if (cmpSeleccionado == null) {
            Estilo.info(this, "Seleccione un médico de la tabla");
            return;
        }
        if (!Estilo.confirmar(this, "¿Seguro que desea eliminar este médico?")) {
            return;
        }
        try {
            medCtrl.eliminar(cmpSeleccionado);
            limpiarMedico();
            cargarMedicos();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void limpiarMedico() {
        cmpSeleccionado = null;
        txtDni.setText("");
        txtCmp.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        if (cboEspecialidad.getItemCount() > 0) {
            cboEspecialidad.setSelectedIndex(0);
        }
        tblMedicos.clearSelection();
        txtDni.requestFocus();
        actualizarBotonesMedico(false);

    }

    private void actualizarBotonesMedico(boolean modoEdicion) {
        btnGuardarMed.setEnabled(!modoEdicion);
        btnEditarMed.setEnabled(modoEdicion);
        btnEliminarMed.setEnabled(modoEdicion);
        btnReemplazo.setEnabled(modoEdicion);
    }

    //para reemplazar al doctor
    private void solicitarReemplazoColega() {
        int fila = tblMedicos.getSelectedRow();
        if (fila < 0 || fila >= medicos.size()) {
            Estilo.info(this, "Seleccione en la tabla al médico que necesita reemplazo");
            return;
        }
        Medico enfermo = medicos.get(fila);

        // Filtrar colegas de la misma especialidad (sin incluirse a sí mismo)
        List<Medico> colegas = new ArrayList<>();
        for (Medico m : medicos) {
            if (m.getId() != enfermo.getId()
                    && m.getEspecialidad().getId() == enfermo.getEspecialidad().getId()) {
                colegas.add(m);
            }
        }

        if (colegas.isEmpty()) {
            Estilo.info(this, "No hay otros médicos registrados en " + enfermo.getEspecialidad().getNombre());
            return;
        }

        JComboBox<Medico> cboColega = new JComboBox<>(colegas.toArray(new Medico[0]));
        JTextField txtFechaTurno = new JTextField(java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        JTextField txtRangoTurno = new JTextField("10:00 - 14:00");

        Object[] formulario = {
            "Médico ausente: Dr(a). " + enfermo.getNombreCompleto(),
            "Especialidad: " + enfermo.getEspecialidad().getNombre(),
            "Colega sustituto:", cboColega,
            "Fecha a cubrir (dd/MM/yyyy):", txtFechaTurno,
            "Horario del turno:", txtRangoTurno
        };

        int opcion = javax.swing.JOptionPane.showConfirmDialog(
                this, formulario, "Consultar Reemplazo por WhatsApp",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);

        /*if (opcion == javax.swing.JOptionPane.OK_OPTION) {
            try {
                Medico sustituto = (Medico) cboColega.getSelectedItem();
                java.time.LocalDate fecha = java.time.LocalDate.parse(txtFechaTurno.getText().trim(),
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                String turno = txtRangoTurno.getText().trim();

                util.WhatsAppUtil.solicitarReemplazoMedico(
                        sustituto.getTelefono(),
                        sustituto.getNombreCompleto(),
                        enfermo.getNombreCompleto(),
                        enfermo.getEspecialidad().getNombre(),
                        fecha,
                        turno
                );
            } catch (java.time.format.DateTimeParseException ex) {
                Estilo.error(this, new Exception("Formato de fecha inválido. Use dd/MM/yyyy"));
            } catch (Exception ex) {
                Estilo.error(this, ex);
            }
        }*/
        if (opcion == javax.swing.JOptionPane.OK_OPTION) {
            try {
                Medico sustituto = (Medico) cboColega.getSelectedItem();
                java.time.LocalDate fecha = java.time.LocalDate.parse(txtFechaTurno.getText().trim(),
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                String turno = txtRangoTurno.getText().trim();

                new Thread(() -> {
                    try {
                        util.WhatsAppUtil.solicitarReemplazoMedico(
                                sustituto.getTelefono(),
                                sustituto.getNombreCompleto(),
                                enfermo.getNombreCompleto(),
                                enfermo.getEspecialidad().getNombre(),
                                fecha,
                                turno
                        );
                        javax.swing.SwingUtilities.invokeLater(()
                                -> Estilo.info(this, "Solicitud enviada por WhatsApp al Dr(a). " + sustituto.getNombreCompleto()));
                    } catch (Exception ex) {
                        javax.swing.SwingUtilities.invokeLater(() -> Estilo.error(this, ex));
                    }
                }).start();

            } catch (java.time.format.DateTimeParseException ex) {
                Estilo.error(this, new Exception("Formato de fecha inválido. Use dd/MM/yyyy"));
            }
        }

    }

    // =================== PESTAÑA ESPECIALIDADES ===================
    private JPanel panelEspecialidades() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel f = Estilo.formulario("DATOS DE LA ESPECIALIDAD");
        Estilo.campo(f, 0, "Nombre:", txtEspecialidad);

        JButton btnGuardar = Estilo.boton("Guardar");
        JButton btnEditar = Estilo.boton("Editar");
        JButton btnEliminar = Estilo.boton("Eliminar");
        JButton btnNuevo = Estilo.boton("Nuevo");
        Estilo.ancho(f, 1, Estilo.panelBotones(btnGuardar, btnEditar, btnEliminar, btnNuevo));

        p.add(f, BorderLayout.NORTH);
        p.add(new JScrollPane(tblEsp), BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> {
            try {
                espCtrl.guardar(txtEspecialidad.getText());
                limpiarEspecialidad();
                cargarEspecialidades();
            } catch (Exception ex) {
                Estilo.error(this, ex);
            }
        });
        btnEditar.addActionListener(e -> {
            if (idEsp <= 0) {
                Estilo.info(this, "Seleccione una especialidad de la tabla");
                return;
            }
            try {
                espCtrl.editar(idEsp, txtEspecialidad.getText());
                limpiarEspecialidad();
                cargarEspecialidades();
                cargarMedicos();
            } catch (Exception ex) {
                Estilo.error(this, ex);
            }
        });
        btnEliminar.addActionListener(e -> {
            if (idEsp <= 0) {
                Estilo.info(this, "Seleccione una especialidad de la tabla");
                return;
            }
            if (!Estilo.confirmar(this, "¿Eliminar esta especialidad?")) {
                return;
            }
            try {
                espCtrl.eliminar(idEsp);
                limpiarEspecialidad();
                cargarEspecialidades();
            } catch (Exception ex) {
                Estilo.error(this, ex);
            }
        });
        btnNuevo.addActionListener(e -> limpiarEspecialidad());

        tblEsp.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int fila = tblEsp.getSelectedRow();
            if (fila >= 0 && fila < especialidades.size()) {
                idEsp = especialidades.get(fila).getId();
                txtEspecialidad.setText(especialidades.get(fila).getNombre());
            }
        });
        return p;
    }

    private void limpiarEspecialidad() {
        idEsp = 0;
        txtEspecialidad.setText("");
        tblEsp.clearSelection();
    }

    // =================== PESTAÑA HORARIOS ===================
    private JPanel panelHorarios() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel f = Estilo.formulario("HORARIOS DE ATENCIÓN DEL MÉDICO");
        Estilo.campo(f, 0, "Médico:", cboMedHorario);
        Estilo.campo(f, 1, "Día de semana:", cboDia);
        Estilo.campo(f, 2, "Hora Inicio (HH:mm):", txtHoraInicio);
        Estilo.campo(f, 3, "Hora Fin (HH:mm):", txtHoraFin);
        Estilo.campo(f, 4, "Cálculo automático:", lblCuposCalculados);

        JButton btnAgregarHor = Estilo.boton("Agregar Horario");
        JButton btnEliminarHor = Estilo.boton("Eliminar Horario");
        Estilo.ancho(f, 5, Estilo.panelBotones(btnAgregarHor, btnEliminarHor));

        p.add(f, BorderLayout.NORTH);
        p.add(new JScrollPane(tblHorarios), BorderLayout.CENTER);

        FocusAdapter calcListener = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                actualizarCalculoCupos();
            }
        };
        txtHoraInicio.addActionListener(e -> actualizarCalculoCupos());
        txtHoraFin.addActionListener(e -> actualizarCalculoCupos());
        txtHoraInicio.addFocusListener(calcListener);
        txtHoraFin.addFocusListener(calcListener);

        cboMedHorario.addActionListener(e -> cargarTablaHorarios());

        btnAgregarHor.addActionListener(e -> agregarHorario());
        btnEliminarHor.addActionListener(e -> eliminarHorario());

        tblHorarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblHorarios.getSelectedRow();
                if (fila >= 0 && fila < horariosMedico.size()) {
                    idHorarioSel = horariosMedico.get(fila).getId();
                }
            }
        });

        return p;
    }

    private void actualizarCalculoCupos() {
        try {
            LocalTime ini = LocalTime.parse(txtHoraInicio.getText().trim());
            LocalTime fin = LocalTime.parse(txtHoraFin.getText().trim());
            long mins = Duration.between(ini, fin).toMinutes();
            if (mins >= 30) {
                lblCuposCalculados.setText("Citas posibles en este turno: " + (mins / 30) + " citas (30 min c/u)");
            } else {
                lblCuposCalculados.setText("Rango inválido (debe ser de al menos 30 minutos)");
            }
        } catch (Exception ex) {
            lblCuposCalculados.setText("Formato inválido. Use HH:mm (ej. 10:00 y 14:00)");
        }
    }

    private void cargarTablaHorarios() {
        modHorarios.setRowCount(0);
        idHorarioSel = 0;
        Object sel = cboMedHorario.getSelectedItem();
        if (!(sel instanceof Medico)) {
            return;
        }
        try {
            String[] dias = {"", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
            horariosMedico = medCtrl.listarHorarios(((Medico) sel).getId());
            for (Horario h : horariosMedico) {
                long citas = Duration.between(h.getHoraInicio(), h.getHoraFin()).toMinutes() / 30;
                modHorarios.addRow(new Object[]{
                    h.getId(), dias[h.getDiaSemana()], h.getHoraInicio(), h.getHoraFin(), citas + " citas"
                });
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void agregarHorario() {
        try {
            Object sel = cboMedHorario.getSelectedItem();
            if (!(sel instanceof Medico)) {
                Estilo.info(this, "Seleccione un médico");
                return;
            }
            LocalTime ini = LocalTime.parse(txtHoraInicio.getText().trim());
            LocalTime fin = LocalTime.parse(txtHoraFin.getText().trim());
            int dia = cboDia.getSelectedIndex() + 1;

            medCtrl.agregarHorario(((Medico) sel).getId(), dia, ini, fin);
            Estilo.info(this, "Horario agregado correctamente");
            cargarTablaHorarios();
        } catch (DateTimeParseException ex) {
            Estilo.error(this, new Exception("Formato de hora inválido. Use HH:mm (ej. 10:00 o 14:30)"));
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void eliminarHorario() {
        if (idHorarioSel <= 0) {
            Estilo.info(this, "Seleccione un horario de la tabla");
            return;
        }
        if (!Estilo.confirmar(this, "¿Eliminar este turno de atención?")) {
            return;
        }
        try {
            medCtrl.eliminarHorario(idHorarioSel);
            idHorarioSel = 0;
            cargarTablaHorarios();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }
}
