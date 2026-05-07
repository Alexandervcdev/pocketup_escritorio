package Ui.panels;
import Model.CategoriaDto;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoriasPanel extends JPanel {

    private DefaultTableModel modeloTabla;
    private JTable tablaCategorias;

    public CategoriasPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // --- CABECERA ---
        JPanel panelCabecera = new JPanel(new BorderLayout());
        panelCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Categorías Globales (Sistema)");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        JButton btnNueva = new JButton("+ Nueva Categoría Base");
        btnNueva.setBackground(new Color(41, 128, 185)); // Azul bonito
        btnNueva.setForeground(Color.WHITE);

        panelCabecera.add(lblTitulo, BorderLayout.WEST);
        panelCabecera.add(btnNueva, BorderLayout.EAST);
        add(panelCabecera, BorderLayout.NORTH);

        // --- TABLA ---
        String[] columnas = {"ID", "Nombre", "Icono (Material)", "Color (Hex)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaCategorias = new JTable(modeloTabla);
        tablaCategorias.setRowHeight(30);
        tablaCategorias.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tablaCategorias.setFont(new Font("SansSerif", Font.PLAIN, 14));

        add(new JScrollPane(tablaCategorias), BorderLayout.CENTER);

        // --- EVENTOS ---
        btnNueva.addActionListener(e -> mostrarDialogoCreacion());

        cargarCategorias();
    }

    private void cargarCategorias() {
        modeloTabla.setRowCount(0);
        RetrofitClient.getApiService().obtenerCategoriasBase().enqueue(new Callback<List<CategoriaDto>>() {
            @Override
            public void onResponse(Call<List<CategoriaDto>> call, Response<List<CategoriaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SwingUtilities.invokeLater(() -> {
                        for (CategoriaDto c : response.body()) {
                            modeloTabla.addRow(new Object[]{c.getId(), c.getNombre(), c.getIcono(), c.getColor()});
                        }
                    });
                }
            }
            @Override
            public void onFailure(Call<List<CategoriaDto>> call, Throwable t) {
                JOptionPane.showMessageDialog(CategoriasPanel.this, "Error de conexión");
            }
        });
    }

    private void mostrarDialogoCreacion() {
        // Truco rápido para crear un formulario sin hacer una ventana nueva
        JTextField txtNombre = new JTextField();
        JTextField txtIcono = new JTextField("ic_"); // Sugerencia inicial
        JTextField txtColor = new JTextField("#");

        Object[] formulario = {
                "Nombre de la Categoría:", txtNombre,
                "Nombre del Icono (Ej: ic_home):", txtIcono,
                "Color Hexadecimal (Ej: #FF0000):", txtColor
        };

        int opcion = JOptionPane.showConfirmDialog(this, formulario, "Crear Categoría del Sistema", JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {
            String nombre = txtNombre.getText().trim();
            String icono = txtIcono.getText().trim();
            String color = txtColor.getText().trim();

            if (nombre.isEmpty() || icono.isEmpty() || color.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Llamamos a la API
            CategoriaDto nueva = new CategoriaDto(nombre, icono, color);
            RetrofitClient.getApiService().crearCategoriaBase(nueva).enqueue(new Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        JOptionPane.showMessageDialog(CategoriasPanel.this, "Categoría creada correctamente.");
                        cargarCategorias(); // Recargamos la tabla
                    }
                }
                @Override
                public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                    JOptionPane.showMessageDialog(CategoriasPanel.this, "Fallo al crear la categoría.");
                }
            });
        }
    }
}
