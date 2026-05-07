package Ui.panels;

import Model.ConfiguracionDto;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import javax.swing.*;
import java.awt.*;

public class AjustesPanel extends JPanel {

    private JTextField txtXpPorNivel;
    private JButton btnGuardar;

    // --- 🚨 NUEVO: Variables para no borrar el mantenimiento al guardar la XP ---
    private boolean mantenimientoActual = false;
    private String tituloMantenimientoActual = "";
    private String mensajeMantenimientoActual = "";

    public AjustesPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Título
        JLabel lblTitulo = new JLabel("Ajustes del Sistema y Gamificación");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(lblTitulo, BorderLayout.NORTH);

        // Contenedor tipo "Tarjeta" para el formulario
        JPanel cardFormulario = new JPanel(new GridBagLayout());
        cardFormulario.setBackground(Color.WHITE);
        cardFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, new Color(142, 68, 173)), // Borde morado gamificación
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 1: Label
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblInfo = new JLabel("Configuración de Progresión (Fórmula de Niveles)");
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 18));
        cardFormulario.add(lblInfo, gbc);

        // Fila 2: Input XP
        gbc.gridy = 1;
        cardFormulario.add(new JLabel("XP requerida para subir 1 nivel (Por defecto: 100):"), gbc);

        gbc.gridx = 1;
        txtXpPorNivel = new JTextField(10);
        txtXpPorNivel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        cardFormulario.add(txtXpPorNivel, gbc);

        // Fila 3: Botón Guardar
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        btnGuardar = new JButton("Guardar Cambios");
        btnGuardar.setBackground(new Color(46, 204, 113));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 14));
        cardFormulario.add(btnGuardar, gbc);

        // Ponemos la tarjeta arriba, no en el centro para que no se estire raro
        JPanel contenedorNorte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        contenedorNorte.setOpaque(false);
        contenedorNorte.add(cardFormulario);
        add(contenedorNorte, BorderLayout.CENTER);

        // Eventos
        btnGuardar.addActionListener(e -> ejecutarGuardado());

        // Cargar datos actuales
        cargarConfiguracionActual();
    }

    private void cargarConfiguracionActual() {
        RetrofitClient.getApiService().obtenerConfiguracion().enqueue(new Callback<ConfiguracionDto>() {
            @Override
            public void onResponse(Call<ConfiguracionDto> call, Response<ConfiguracionDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ConfiguracionDto config = response.body();
                    SwingUtilities.invokeLater(() -> {
                        // Pintamos la XP en el formulario
                        txtXpPorNivel.setText(String.valueOf(config.getXpPorNivel()));

                        // --- 🚨 NUEVO: Guardamos el estado del mantenimiento "en la sombra" ---
                        mantenimientoActual = config.isMantenimientoActivo();
                        tituloMantenimientoActual = config.getTituloMantenimiento() != null ? config.getTituloMantenimiento() : "";
                        mensajeMantenimientoActual = config.getMensajeMantenimiento() != null ? config.getMensajeMantenimiento() : "";
                    });
                }
            }
            @Override
            public void onFailure(Call<ConfiguracionDto> call, Throwable t) {
                JOptionPane.showMessageDialog(AjustesPanel.this, "Error de red al cargar ajustes");
            }
        });
    }

    private void ejecutarGuardado() {
        try {
            int nuevaXp = Integer.parseInt(txtXpPorNivel.getText());

            // --- 🚨 NUEVO: Enviamos la nueva XP, pero REENVIAMOS el mantenimiento tal cual estaba ---
            ConfiguracionDto dto = new ConfiguracionDto(nuevaXp, mantenimientoActual, tituloMantenimientoActual, mensajeMantenimientoActual);

            RetrofitClient.getApiService().guardarConfiguracion(dto).enqueue(new Callback<ConfiguracionDto>() {
                @Override
                public void onResponse(Call<ConfiguracionDto> call, Response<ConfiguracionDto> response) {
                    if (response.isSuccessful()) {
                        JOptionPane.showMessageDialog(AjustesPanel.this, "Ajustes de gamificación actualizados con éxito.");
                    }
                }
                @Override
                public void onFailure(Call<ConfiguracionDto> call, Throwable t) {
                    JOptionPane.showMessageDialog(AjustesPanel.this, "Fallo al guardar.");
                }
            });
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, introduce un número válido para la XP.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}