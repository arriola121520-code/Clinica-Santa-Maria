package Interface;

import controller.LoginController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class inicioAdmi extends JFrame {

    private final LoginController controller = new LoginController();
    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public inicioAdmi() {
        Estilo.configurarVentana(this, "Clínica Santa María - Inicio de sesión", 740, 430);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(crearLateral(), BorderLayout.WEST);
        add(crearFormulario(), BorderLayout.CENTER);

        txtUsuario.addActionListener(e -> txtPassword.requestFocus());
    }

    private JPanel crearLateral() {
        JPanel p = new Estilo.PanelPortada(new Color(0, 74, 112, 190));
        p.setLayout(new GridBagLayout());
        p.setPreferredSize(new Dimension(300, 0));

        JLabel nombre = new JLabel("<html><div style='text-align:center'>CLÍNICA<br>SANTA MARÍA</div></html>",
                SwingConstants.CENTER);
        nombre.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28));
        nombre.setForeground(Color.WHITE);

        JLabel lema = new JLabel("Sistema de gestión de citas", SwingConstants.CENTER);
        lema.setFont(Estilo.NORMAL);
        lema.setForeground(new Color(220, 235, 245));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 16, 0);
        p.add(Estilo.logo(84), g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 10, 0);
        p.add(nombre, g);
        g.gridy = 2;
        p.add(lema, g);
        return p;
    }

    private JPanel crearFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 30, 4, 30);

        g.gridy = 0;
        JLabel t = Estilo.titulo("Iniciar sesión");
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        p.add(t, g);

        g.gridy = 1;
        p.add(Estilo.etiqueta("Usuario"), g);
        g.gridy = 2;
        p.add(txtUsuario, g);

        g.gridy = 3;
        g.insets = new Insets(14, 30, 4, 30);
        p.add(Estilo.etiqueta("Contraseña"), g);
        g.gridy = 4;
        g.insets = new Insets(4, 30, 4, 30);
        p.add(txtPassword, g);

        JButton btnIngresar = Estilo.boton("INGRESAR");
        JButton btnSalir = Estilo.boton("SALIR");
        g.gridy = 5;
        g.insets = new Insets(20, 30, 4, 30);
        p.add(Estilo.panelBotones(btnIngresar, btnSalir), g);

        g.gridy = 6;
        g.insets = new Insets(14, 30, 4, 30);
        JLabel version = Estilo.etiqueta("v1.0 - © 2026");
        version.setForeground(Estilo.GRIS);
        p.add(version, g);

        btnIngresar.addActionListener(e -> ingresar());
        btnSalir.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> ingresar());
        return p;
    }

    private void ingresar() {
        try {
            controller.login(txtUsuario.getText(), new String(txtPassword.getPassword()));
            new dashboard().setVisible(true);
            dispose();
        } catch (Exception ex) {
            Estilo.error(this, ex);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
}