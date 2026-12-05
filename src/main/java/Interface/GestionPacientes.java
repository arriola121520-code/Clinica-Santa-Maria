package Interface;

import controller.PacienteController;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Paciente;

public class GestionPacientes extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PacienteController controller = new PacienteController();

    private final JTextField txtDni = new JTextField(20);
    private final JTextField txtNombres = new JTextField(20);
    private final JTextField txtApellidos = new JTextField(20);
    private final JTextField txtFechaNac = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtDireccion = new JTextField(20);
    private final JTextField txtBuscar = new JTextField(20);
    private final JLabel lblTotal = Estilo.etiqueta("Total de pacientes: 0");

    private final DefaultTableModel modelo = Estilo.modelo("DNI", "Nombres", "Apellidos", "Teléfono");
    private final JTable tabla = Estilo.tabla(modelo);

    private List<Paciente> pacientes = new ArrayList<>();
    private String dniSeleccionado = null;   // el paciente se identifica solo por su DNI
    private final JButton btnGuardar = Estilo.boton("Guardar");
    private final JButton btnEditar = Estilo.boton("Editar");
    private final JButton btnEliminar = Estilo.boton("Eliminar");
    private final JButton btnNuevo = Estilo.boton("Nuevo");

    public GestionPacientes() {
        Estilo.configurarVentana(this, "Gestión de Pacientes");
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);

        cargarTabla(null);
        actualizarEstadoBotones(false);
        txtDni.addActionListener(e -> autocompletarPersona());
        txtDni.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                autocompletarPersona();
            }
        });

    }

    private JPanel crearFormulario() {
        JPanel f = Estilo.formulario("DATOS DEL PACIENTE");
        Estilo.campo(f, 0, "DNI (8 dígitos):", txtDni);
        Estilo.campo(f, 1, "Nombres:", txtNombres);
        Estilo.campo(f, 2, "Apellidos:", txtApellidos);
        Estilo.campo(f, 3, "F. Nacimiento (dd/MM/yyyy):", txtFechaNac);
        Estilo.campo(f, 4, "Teléfono:", txtTelefono);
        Estilo.campo(f, 5, "Email:", txtEmail);
        Estilo.campo(f, 6, "Dirección:", txtDireccion);

        Estilo.ancho(f, 7, Estilo.panelBotones(btnGuardar, btnEditar, btnEliminar, btnNuevo));

        btnGuardar.addActionListener(e -> guardar());
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnNuevo.addActionListener(e -> limpiar());
        return f;
    }

    private JPanel crearTabla() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JButton btnBuscar = Estilo.boton("Buscar");
        JPanel busqueda = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        busqueda.setOpaque(false);
        busqueda.add(Estilo.etiqueta("Buscar (DNI o nombre):"));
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

    private void cargarTabla(String filtro) {
        try {
            pacientes = controller.buscar(filtro);
            modelo.setRowCount(0);
            for (Paciente p : pacientes) {
                modelo.addRow(new Object[]{p.getDni(), p.getNombres(),
                    p.getApellidos(), p.getTelefono()});
            }
            lblTotal.setText("Total de pacientes: " + pacientes.size());
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= pacientes.size()) {
            return;
        }
        Paciente p = pacientes.get(fila);
        dniSeleccionado = p.getDni();
        txtDni.setText(p.getDni());
        txtDni.setEditable(false);
        txtNombres.setText(p.getNombres());
        txtApellidos.setText(p.getApellidos());
        txtFechaNac.setText(p.getFechaNacimiento() != null ? p.getFechaNacimiento().format(FORMATO) : "");
        txtTelefono.setText(p.getTelefono());
        txtEmail.setText(p.getEmail());
        txtDireccion.setText(p.getDireccion());
        actualizarEstadoBotones(true);

    }

    private LocalDate leerFecha() throws Exception {
        String t = txtFechaNac.getText().trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t, FORMATO);
        } catch (DateTimeParseException ex) {
            throw new Exception("La fecha debe tener el formato dd/MM/yyyy (ej. 15/03/1985)");
        }
    }

    private void guardar() {
        try {
            controller.guardar(txtDni.getText(), txtNombres.getText(), txtApellidos.getText(),
                    leerFecha(), txtTelefono.getText(), txtEmail.getText(), txtDireccion.getText());
            Estilo.info(this, "Paciente registrado correctamente");
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void editar() {
        if (dniSeleccionado == null) {
            Estilo.info(this, "Seleccione un paciente de la tabla");
            return;
        }
        try {
            controller.editar(dniSeleccionado, txtNombres.getText(),
                    txtApellidos.getText(), leerFecha(), txtTelefono.getText(),
                    txtEmail.getText(), txtDireccion.getText());
            Estilo.info(this, "Paciente actualizado correctamente");
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void eliminar() {
        if (dniSeleccionado == null) {
            Estilo.info(this, "Seleccione un paciente de la tabla");
            return;
        }
        if (!Estilo.confirmar(this, "¿Seguro que desea eliminar este paciente?")) {
            return;
        }
        try {
            controller.eliminar(dniSeleccionado);
            limpiar();
            cargarTabla(null);
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void limpiar() {
        dniSeleccionado = null;
        txtDni.setEditable(true);
        txtDni.setText("");
        txtNombres.setEditable(true);
        txtApellidos.setEditable(true);
        txtNombres.setText("");
        txtApellidos.setText("");
        txtFechaNac.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtDireccion.setText("");
        tabla.clearSelection();
        txtDni.requestFocus();
        actualizarEstadoBotones(false);

    }

    private void autocompletarPersona() {
        if (dniSeleccionado != null) {
            return;
        }
        String dni = txtDni.getText().trim();
        if (dni.length() != 8) {
            return;
        }

        try {
            modelo.Persona per = controller.buscarPersonaPorDni(dni);
            if (per != null) {
                txtNombres.setText(per.getNombres());
                txtApellidos.setText(per.getApellidos());
                txtTelefono.setText(per.getTelefono() != null ? per.getTelefono() : "");
                txtEmail.setText(per.getEmail() != null ? per.getEmail() : "");

                txtNombres.setEditable(false);
                txtApellidos.setEditable(false);
                txtFechaNac.requestFocus();
            } else {
                txtNombres.setEditable(true);
                txtApellidos.setEditable(true);
            }
        } catch (Exception ex) {
            // Ignora errores silenciosamente mientras se escribe el DNI
        }
    }

    private void actualizarEstadoBotones(boolean modoEdicion) {
        btnGuardar.setEnabled(!modoEdicion);
        btnEditar.setEnabled(modoEdicion);
        btnEliminar.setEnabled(modoEdicion);
    }

}
