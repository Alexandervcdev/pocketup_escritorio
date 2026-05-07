package Main;

import Ui.panels.AjustesPanel;
import Ui.panels.CategoriasPanel;
import Ui.panels.DashboardPanel;
import Ui.panels.UsuariosPanel;
import Ui.panels.MantenimientoPanel; // <--- NUEVO IMPORT
import com.formdev.flatlaf.FlatDarkLaf; // Tema oscuro moderno
import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    public Main() {
        // Configuración básica de la ventana
        setTitle("PocketUp - Panel de Administrador");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(new BorderLayout());

        // --- 🚨 NUEVO: CAMBIAR EL ICONO DE LA TAZA DE JAVA ---
        try {
            // Busca la imagen en la carpeta src/main/resources/
            java.net.URL iconURL = getClass().getResource("/logo.png");
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                setIconImage(icon.getImage());
            } else {
                System.out.println("Aviso: No se encontró logo.png en resources");
            }
        } catch (Exception e) {
            System.err.println("Error al cargar el icono: " + e.getMessage());
        }

        // 1. BARRA LATERAL (Menú)
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(new Color(30, 30, 30)); // Gris muy oscuro
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel lblLogo = new JLabel("PocketUp Admin");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));

        // Creación de botones
        JButton btnInicio = crearBotonMenu("Inicio");
        JButton btnUsuarios = crearBotonMenu("Gestión de Usuarios");
        JButton btnCategorias = crearBotonMenu("Categorías Globales");
        JButton btnMantenimiento = crearBotonMenu("Centro de Avisos"); // <--- NUEVO BOTÓN
        JButton btnAjustes = crearBotonMenu("Ajustes del Sistema");

        // Añadir al panel lateral
        sidebar.add(lblLogo);
        sidebar.add(btnInicio);
        sidebar.add(btnUsuarios);
        sidebar.add(btnCategorias);
        sidebar.add(btnMantenimiento); // <--- AÑADIDO AL MENÚ
        sidebar.add(btnAjustes);

        // 2. PANEL CENTRAL (Contenedor de pantallas)
        CardLayout cardLayout = new CardLayout();
        JPanel panelContenedor = new JPanel(cardLayout);

        // Instanciamos nuestras pantallas
        DashboardPanel panelDashboard = new DashboardPanel();
        UsuariosPanel panelUsuarios = new UsuariosPanel();
        CategoriasPanel panelCategorias = new CategoriasPanel();
        MantenimientoPanel panelMantenimiento = new MantenimientoPanel(); // <--- NUEVO PANEL
        AjustesPanel panelAjustes = new AjustesPanel();

        // Las añadimos al contenedor con un "nombre" clave
        panelContenedor.add(panelDashboard, "DASHBOARD");
        panelContenedor.add(panelUsuarios, "USUARIOS");
        panelContenedor.add(panelCategorias, "CATEGORIAS");
        panelContenedor.add(panelMantenimiento, "MANTENIMIENTO"); // <--- NUEVA RUTA
        panelContenedor.add(panelAjustes, "AJUSTES");

        // Ensamblamos la ventana principal
        add(sidebar, BorderLayout.WEST);
        add(panelContenedor, BorderLayout.CENTER);

        // 3. EVENTOS DEL MENÚ
        btnInicio.addActionListener(e -> cardLayout.show(panelContenedor, "DASHBOARD"));
        btnUsuarios.addActionListener(e -> cardLayout.show(panelContenedor, "USUARIOS"));
        btnCategorias.addActionListener(e -> cardLayout.show(panelContenedor, "CATEGORIAS"));
        btnMantenimiento.addActionListener(e -> cardLayout.show(panelContenedor, "MANTENIMIENTO")); // <--- NUEVO EVENTO
        btnAjustes.addActionListener(e -> cardLayout.show(panelContenedor, "AJUSTES"));
    }

    // Método auxiliar para botones bonitos
    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(250, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(30, 30, 30));
        btn.setForeground(Color.LIGHT_GRAY);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Efecto Hover visual (opcional pero le da el toque premium)
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(50, 50, 50));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(30, 30, 30));
            }
        });

        return btn;
    }

    public static void main(String[] args) {
        // ¡LA MAGIA DE FLATLAF!
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Error al inicializar FlatLaf");
        }

        // Arrancamos la interfaz
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}