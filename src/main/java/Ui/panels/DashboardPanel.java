package Ui.panels;
import javax.swing.*;
import java.awt.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import Network.RetrofitClient;
import Model.DashboardStatsResponse;

public class DashboardPanel extends JPanel {

    private JLabel lblUsuariosValor;
    private JLabel lblMovimientosValor;
    private JLabel lblNivelValor;
    private JLabel lblEstadoValor;

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblTitulo = new JLabel("Resumen del Sistema");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel gridTarjetas = new JPanel(new GridLayout(2, 2, 25, 25));
        gridTarjetas.setOpaque(false);

        // Inicializamos las tarjetas con texto de "Cargando..."
        lblUsuariosValor = crearLabelValor();
        lblMovimientosValor = crearLabelValor();
        lblNivelValor = crearLabelValor();
        lblEstadoValor = crearLabelValor();

        gridTarjetas.add(crearTarjeta("Usuarios Registrados", lblUsuariosValor, new Color(41, 128, 185)));
        gridTarjetas.add(crearTarjeta("Movimientos Hoy", lblMovimientosValor, new Color(39, 174, 96)));
        gridTarjetas.add(crearTarjeta("Nivel Promedio", lblNivelValor, new Color(142, 68, 173)));
        gridTarjetas.add(crearTarjeta("Estado del Servidor", lblEstadoValor, new Color(46, 204, 113)));

        add(gridTarjetas, BorderLayout.CENTER);

        // ¡Disparamos la llamada a la API!
        cargarDatosDesdeAPI();
    }

    private void cargarDatosDesdeAPI() {
        RetrofitClient.getApiService().obtenerEstadisticas().enqueue(new Callback<DashboardStatsResponse>() {
            @Override
            public void onResponse(Call<DashboardStatsResponse> call, Response<DashboardStatsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DashboardStatsResponse stats = response.body();

                    // IMPORTANTE: Pasamos la actualización de la UI al hilo principal de Swing
                    SwingUtilities.invokeLater(() -> {
                        lblUsuariosValor.setText(String.valueOf(stats.getTotalUsuarios()));
                        lblMovimientosValor.setText(String.valueOf(stats.getMovimientosHoy()));
                        lblNivelValor.setText(stats.getNivelPromedio());
                        lblEstadoValor.setText(stats.getEstado());
                    });
                } else {
                    mostrarError("Error al obtener los datos. Código: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<DashboardStatsResponse> call, Throwable t) {
                mostrarError("No hay conexión con el servidor.");
            }
        });
    }

    private void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            lblUsuariosValor.setText("Error");
            lblMovimientosValor.setText("Error");
            lblNivelValor.setText("Error");
            lblEstadoValor.setText("OFFLINE");
            lblEstadoValor.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, mensaje, "Error de red", JOptionPane.ERROR_MESSAGE);
        });
    }

    // --- MÉTODOS DE DIBUJO ---

    private JLabel crearLabelValor() {
        JLabel lblValor = new JLabel("Cargando...");
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 42));
        lblValor.setForeground(new Color(40, 40, 40));
        return lblValor;
    }

    private JPanel crearTarjeta(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, colorAcento),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitulo.setForeground(new Color(120, 120, 120));

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);

        return card;
    }
}