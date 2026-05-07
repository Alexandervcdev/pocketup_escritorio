package Ui.panels;

import Model.ConfiguracionDto;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import javax.swing.*;
import java.awt.*;

public class MantenimientoPanel extends JPanel {

    private JCheckBox chkMantenimiento;
    private JTextField txtTitulo;
    private JTextArea txtMensaje;
    private JButton btnGuardar;
    private int xpActual = 100; // Guardamos la XP para no sobreescribirla por error

    public MantenimientoPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Título de la pantalla
        JLabel lblTituloPanel = new JLabel("Centro de Control y Avisos");
        lblTituloPanel.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(lblTituloPanel, BorderLayout.NORTH);

        // Contenedor principal
        JPanel cardFormulario = new JPanel(new GridBagLayout());
        cardFormulario.setBackground(Color.WHITE);
        cardFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, new Color(231, 76, 60)), // Borde rojo alerta
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // 1. Interruptor
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        chkMantenimiento = new JCheckBox("ACTIVAR MODO MANTENIMIENTO (Bloquea el acceso a todos los usuarios)");
        chkMantenimiento.setFont(new Font("SansSerif", Font.BOLD, 16));
        chkMantenimiento.setForeground(new Color(192, 57, 43)); // Letra roja
        chkMantenimiento.setOpaque(false);
        cardFormulario.add(chkMantenimiento, gbc);

        // 2. Título del Aviso
        gbc.gridy = 1; gbc.gridwidth = 1;
        cardFormulario.add(new JLabel("Título del Aviso:"), gbc);

        gbc.gridx = 1;
        txtTitulo = new JTextField(20);
        txtTitulo.setFont(new Font("SansSerif", Font.PLAIN, 16));
        cardFormulario.add(txtTitulo, gbc);

        // 3. Mensaje del Aviso
        gbc.gridx = 0; gbc.gridy = 2;
        cardFormulario.add(new JLabel("Mensaje Completo:"), gbc);

        gbc.gridx = 1;
        txtMensaje = new JTextArea(4, 20);
        txtMensaje.setLineWrap(true);
        txtMensaje.setWrapStyleWord(true);
        txtMensaje.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JScrollPane scrollMensaje = new JScrollPane(txtMensaje);
        cardFormulario.add(scrollMensaje, gbc);

        // 4. Botón Guardar
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        btnGuardar = new JButton("Guardar Estado y Notificar");
        btnGuardar.setBackground(new Color(231, 76, 60)); // Rojo
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 16));
        cardFormulario.add(btnGuardar, gbc);

        JPanel contenedorNorte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        contenedorNorte.setOpaque(false);
        contenedorNorte.add(cardFormulario);
        add(contenedorNorte, BorderLayout.CENTER);

        // Eventos
        btnGuardar.addActionListener(e -> ejecutarGuardado());

        // Cargar datos al abrir
        cargarEstadoActual();
    }

    private void cargarEstadoActual() {
        RetrofitClient.getApiService().obtenerConfiguracion().enqueue(new Callback<ConfiguracionDto>() {
            @Override
            public void onResponse(Call<ConfiguracionDto> call, Response<ConfiguracionDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ConfiguracionDto config = response.body();
                    SwingUtilities.invokeLater(() -> {
                        xpActual = config.getXpPorNivel(); // Guardamos en memoria para no borrarla al hacer PUT
                        chkMantenimiento.setSelected(config.isMantenimientoActivo());
                        txtTitulo.setText(config.getTituloMantenimiento());
                        txtMensaje.setText(config.getMensajeMantenimiento());
                    });
                }
            }
            @Override
            public void onFailure(Call<ConfiguracionDto> call, Throwable t) {
                JOptionPane.showMessageDialog(MantenimientoPanel.this, "Error cargando estado del sistema.");
            }
        });
    }

    private void ejecutarGuardado() {
        boolean activo = chkMantenimiento.isSelected();
        String titulo = txtTitulo.getText().trim();
        String mensaje = txtMensaje.getText().trim();

        if (activo && (titulo.isEmpty() || mensaje.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Si activas el mantenimiento, debes escribir un título y un mensaje.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Creamos el DTO mezclando la XP anterior con los nuevos datos de mantenimiento
        ConfiguracionDto dto = new ConfiguracionDto(xpActual, activo, titulo, mensaje);

        RetrofitClient.getApiService().guardarConfiguracion(dto).enqueue(new Callback<ConfiguracionDto>() {
            @Override
            public void onResponse(Call<ConfiguracionDto> call, Response<ConfiguracionDto> response) {
                if (response.isSuccessful()) {
                    String msg = activo ? "¡MODO MANTENIMIENTO ACTIVADO! Nadie podrá entrar a la app." : "Servicio restaurado a la normalidad.";
                    JOptionPane.showMessageDialog(MantenimientoPanel.this, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            @Override
            public void onFailure(Call<ConfiguracionDto> call, Throwable t) {
                JOptionPane.showMessageDialog(MantenimientoPanel.this, "Fallo al guardar.");
            }
        });
    }
}