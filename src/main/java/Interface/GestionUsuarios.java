package Interface;

import controller.UsuarioController;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Usuario;

public class GestionUsuarios extends JFrame {

    private final UsuarioController controller = new UsuarioController();

    private final JTextField txtUsername = new JTextField(20);
    private final JTextField txtNombre = new JTextField(20);
    private final JComboBox<String> cboRol = new JComboBox<>(new String[]{"RECEPCIONISTA", "ADMIN"});
    private final JPasswordField txtPassword = new JPasswordField(20);

    private final DefaultTableModel modelo = Estilo.modelo("ID", "Usuario", "Nombre", "Rol", "Estado");
    private final JTable tabla = Estilo.tabla(modelo);

    private List<Usuario> usuarios = new ArrayList<>();
    private int idSeleccionado = 0;

    public GestionUsuarios() {
        Estilo.configurarVentana(this, "Gestión de Usuarios");
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel f = Estilo.formulario("DATOS DEL USUARIO");
        Estilo.campo(f, 0, "Usuario (4-30 caracteres):", txtUsername);
        Estilo.campo(f, 1, "Nombre completo:", txtNombre);
        Estilo.campo(f, 2, "Rol:", cboRol);
        Estilo.campo(f, 3, "Contraseña (mín. 6):", txtPassword);

        JButton btnGuardar = Estilo.boton("Guardar nuevo");
        JButton btnEditar = Estilo.boton("Editar nombre/rol");
        JButton btnClave = Estilo.boton("Cambiar contraseña");
        JButton btnEstado = Estilo.boton("Activar / Desactivar");
        JButton btnNuevo = Estilo.boton("Nuevo");
        Estilo.ancho(f, 4, Estilo.panelBotones(btnGuardar, btnEditar, btnClave, btnEstado, btnNuevo));

        add(f, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardar());
        btnEditar.addActionListener(e -> editar());
        btnClave.addActionListener(e -> cambiarClave());
        btnEstado.addActionListener(e -> cambiarEstado());
        btnNuevo.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDesdeTabla();
            }
        });

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            usuarios = controller.listar();
            modelo.setRowCount(0);
            for (Usuario u : usuarios) {
                modelo.addRow(new Object[]{u.getId(), u.getUsername(), u.getNombre(), u.getRol(),
                    u.isEstado() ? "Activo" : "Inactivo"});
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= usuarios.size()) {
            return;
        }
        Usuario u = usuarios.get(fila);
        idSeleccionado = u.getId();
        txtUsername.setText(u.getUsername());
        txtNombre.setText(u.getNombre());
        cboRol.setSelectedItem(u.getRol());
        txtPassword.setText("");
    }

    private void guardar() {
        try {
            controller.registrar(txtUsername.getText(), txtNombre.getText(),
                    (String) cboRol.getSelectedItem(), new String(txtPassword.getPassword()));
            Estilo.info(this, "Usuario registrado correctamente");
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void editar() {
        if (idSeleccionado <= 0) {
            Estilo.info(this, "Seleccione un usuario de la tabla");
            return;
        }
        try {
            controller.actualizar(idSeleccionado, txtNombre.getText(), (String) cboRol.getSelectedItem());
            Estilo.info(this, "Usuario actualizado");
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cambiarClave() {
        if (idSeleccionado <= 0) {
            Estilo.info(this, "Seleccione un usuario de la tabla");
            return;
        }
        try {
            controller.cambiarPassword(idSeleccionado, new String(txtPassword.getPassword()));
            Estilo.info(this, "Contraseña actualizada");
            txtPassword.setText("");
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void cambiarEstado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= usuarios.size()) {
            Estilo.info(this, "Seleccione un usuario de la tabla");
            return;
        }
        Usuario u = usuarios.get(fila);
        try {
            if (u.isEstado()) {
                controller.desactivar(u.getId());
            } else {
                controller.activar(u.getId());
            }
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        txtUsername.setText("");
        txtNombre.setText("");
        txtPassword.setText("");
        cboRol.setSelectedIndex(0);
        tabla.clearSelection();
    }
}