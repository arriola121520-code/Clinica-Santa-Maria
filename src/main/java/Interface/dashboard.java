package Interface;

import controller.DashboardController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import modelo.Cita;
import modelo.Sesion;
import modelo.Usuario;

public class dashboard extends JFrame {

    private final DashboardController controller = new DashboardController();

    private final JLabel lblCitasHoy = valor(Estilo.AZUL);
    private final JLabel lblPacientes = valor(Estilo.EXITO);
    private final JLabel lblMedicos = valor(new Color(230, 126, 34));
    private final JLabel lblEspecialidades = valor(new Color(142, 68, 173));
    private final DefaultTableModel modCitas = Estilo.modelo("Hora", "Paciente", "Especialidad");
    private final JTable tblCitasDia = Estilo.tabla(modCitas);

    public dashboard() {
        Estilo.configurarVentana(this, "Clínica Santa María - Panel principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(crearMenu(), BorderLayout.WEST);
        add(crearCentro(), BorderLayout.CENTER);

        JLabel estado = Estilo.etiqueta("  Conectado a MySQL  |  Base de datos: clinica");
        estado.setForeground(Estilo.GRIS);
        estado.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 6));
        add(estado, BorderLayout.SOUTH);

        cargarDatos();
    }

    private static JLabel valor(Color color) {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 34));
        l.setForeground(color);
        return l;
    }

    private JPanel crearMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Estilo.AZUL_OSCURO);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));
        menu.setPreferredSize(new Dimension(210, 0));

        javax.swing.JComponent logo = Estilo.logo(56);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(logo);
        menu.add(Box.createVerticalStrut(8));
        JLabel titulo = new JLabel("<html>CLÍNICA<br>SANTA MARÍA</html>");
        titulo.setFont(Estilo.NEGRITA);
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(titulo);
        menu.add(Box.createVerticalStrut(20));

        agregarBoton(menu, "Pacientes", Estilo.AZUL, () -> new GestionPacientes().setVisible(true));
        agregarBoton(menu, "Citas", Estilo.AZUL, () -> new RegistoCitas().setVisible(true));
        agregarBoton(menu, "Horarios", Estilo.AZUL, () -> new Horariosdisponibles().setVisible(true));
        agregarBoton(menu, "Reportes", Estilo.AZUL, () -> new ReporteCITA().setVisible(true));
        if (Sesion.esAdmin()) {
            agregarBoton(menu, "Médicos", Estilo.AZUL, () -> new gestionMedicos().setVisible(true));
            agregarBoton(menu, "Usuarios", Estilo.AZUL, () -> new GestionUsuarios().setVisible(true));
            agregarBoton(menu, "Respaldar BD", Estilo.EXITO, this::hacerBackup);
            agregarBoton(menu, "Restaurar BD", new Color(230, 126, 34), this::restaurarBackup);
        }
        menu.add(Box.createVerticalGlue());
        agregarBoton(menu, "Actualizar", Estilo.GRIS, this::cargarDatos);
        agregarBoton(menu, "Cerrar sesión", Estilo.PELIGRO, () -> {
            Sesion.cerrar();
            new inicioAdmi().setVisible(true);
            dispose();
        });
        return menu;
    }

    private void agregarBoton(JPanel menu, String texto, Color color, Runnable accion) {
        JButton b = Estilo.boton(texto, color);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.addActionListener(e -> accion.run());
        menu.add(b);
        menu.add(Box.createVerticalStrut(10));
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout(10, 14));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        Usuario u = Sesion.getUsuario();
        String quien = (u == null) ? "(sin sesión)" : u.getNombre() + "  (" + u.getRol() + ")";
        JPanel arriba = new JPanel(new GridLayout(3, 1));
        arriba.setOpaque(false);
        arriba.add(Estilo.titulo("Bienvenido al sistema"));
        arriba.add(Estilo.etiqueta("Usuario: " + quien));
        arriba.add(Estilo.etiqueta("Fecha: " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));

        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 14, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Citas hoy", lblCitasHoy, Estilo.AZUL));
        tarjetas.add(tarjeta("Pacientes activos", lblPacientes, Estilo.EXITO));
        tarjetas.add(tarjeta("Médicos", lblMedicos, new Color(230, 126, 34)));
        tarjetas.add(tarjeta("Especialidades", lblEspecialidades, new Color(142, 68, 173)));

        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.setOpaque(false);
        norte.add(arriba, BorderLayout.NORTH);
        norte.add(tarjetas, BorderLayout.CENTER);

        JLabel subtitulo = Estilo.etiqueta("CITAS DEL DÍA");
        subtitulo.setFont(Estilo.NEGRITA);
        subtitulo.setForeground(Estilo.AZUL);

        JPanel tabla = new JPanel(new BorderLayout(0, 6));
        tabla.setOpaque(false);
        tabla.add(subtitulo, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tblCitasDia);
        sp.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        tabla.add(sp, BorderLayout.CENTER);

        centro.add(norte, BorderLayout.NORTH);
        centro.add(tabla, BorderLayout.CENTER);
        return centro;
    }

    private JPanel tarjeta(String titulo, JLabel valor, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 0, 0, 0, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Estilo.BORDE),
                        BorderFactory.createEmptyBorder(12, 10, 12, 10))));
        JLabel t = Estilo.etiqueta(titulo);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        t.setForeground(Estilo.GRIS);
        p.add(valor, BorderLayout.CENTER);
        p.add(t, BorderLayout.SOUTH);
        return p;
    }

    private void cargarDatos() {
        try {
            lblCitasHoy.setText(String.valueOf(controller.citasHoy()));
            lblPacientes.setText(String.valueOf(controller.pacientesActivos()));
            lblMedicos.setText(String.valueOf(controller.medicosActivos()));
            lblEspecialidades.setText(String.valueOf(controller.especialidades()));

            modCitas.setRowCount(0);
            for (Cita c : controller.citasDelDia()) {
                modCitas.addRow(new Object[]{
                    c.getHora(), c.getPaciente().getNombreCompleto(),
                    c.getMedico().getEspecialidad().getNombre()
                });
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void hacerBackup() {
        try {
            String ruta = util.BackupUtil.generarBackup(this);
            if (ruta != null) {
                Estilo.info(this, "Respaldo generado exitosamente en:\n" + ruta);
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

    private void restaurarBackup() {
        if (!Estilo.confirmar(this, "¿Seguro que desea restaurar la base de datos? Se reemplazarán los datos actuales.")) {
            return;
        }
        try {
            if (util.BackupUtil.restaurarBackup(this)) {
                Estilo.info(this, "Base de datos restaurada correctamente.");
                cargarDatos(); // Refresca los contadores y la tabla del dashboard
            }
        } catch (Exception ex) {
            Estilo.error(this, ex);
        }
    }

}
