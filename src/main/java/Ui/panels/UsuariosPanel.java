package Ui.panels;

import Model.UsuarioResponse;
import Network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class UsuariosPanel extends JPanel {

    private DefaultTableModel modeloTabla;
    private JTable tablaUsuarios;

    public UsuariosPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // --- CABECERA: Título y Buscador ---
        JPanel panelCabecera = new JPanel(new BorderLayout());
        panelCabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Usuarios");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        // Barra de herramientas (Buscador y botón de recargar)
        JPanel panelHerramientas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelHerramientas.setOpaque(false);

        JTextField txtBuscar = new JTextField(15);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar usuario..."); // Magia de FlatLaf
        JButton btnBuscar = new JButton("Buscar");
        JButton btnRecargar = new JButton("Recargar Lista");

        panelHerramientas.add(txtBuscar);
        panelHerramientas.add(btnBuscar);
        panelHerramientas.add(btnRecargar);

        panelCabecera.add(lblTitulo, BorderLayout.WEST);
        panelCabecera.add(panelHerramientas, BorderLayout.EAST);
        add(panelCabecera, BorderLayout.NORTH);

        // --- TABLA DE DATOS ---
        String[] columnas = {"ID", "Nombre", "Email", "Estado", "Fecha Registro"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Evitar que editen escribiendo directamente en la celda
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        // --- MOTOR DE BÚSQUEDA MÁGICO ---
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tablaUsuarios.setRowSorter(sorter);

        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { buscar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { buscar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { buscar(); }

            private void buscar() {
                String texto = txtBuscar.getText();
                if (texto.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    // "(?i)" hace que ignore mayúsculas y minúsculas
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });
        tablaUsuarios.setRowHeight(30); // Filas más altas = diseño más limpio
        tablaUsuarios.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tablaUsuarios.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(tablaUsuarios);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Quitar borde feo por defecto
        add(scrollPane, BorderLayout.CENTER);

        // --- MENÚ CLIC DERECHO ---
        JPopupMenu popupMenu = new JPopupMenu();

        // Botón 1: Alternar Estado
        JMenuItem itemAlternarEstado = new JMenuItem("Suspender / Restaurar");
        itemAlternarEstado.setForeground(new Color(230, 126, 34)); // Naranja de advertencia
        popupMenu.add(itemAlternarEstado);

        popupMenu.addSeparator(); // Una rayita separadora elegante

        // Botón 2: Eliminar (El que ya tenías)
        JMenuItem itemEliminar = new JMenuItem("Eliminar Usuario");
        itemEliminar.setForeground(Color.RED);
        popupMenu.add(itemEliminar);

        tablaUsuarios.setComponentPopupMenu(popupMenu);

        // --- Lógica de Suspender / Restaurar ---
        itemAlternarEstado.addActionListener(e -> {
            int filaSeleccionada = tablaUsuarios.getSelectedRow();
            if (filaSeleccionada != -1) {
                int filaModelo = tablaUsuarios.convertRowIndexToModel(filaSeleccionada);
                Long idUsuario = (Long) modeloTabla.getValueAt(filaModelo, 0);
                String emailUsuario = (String) modeloTabla.getValueAt(filaModelo, 2);
                String estadoActual = (String) modeloTabla.getValueAt(filaModelo, 3); // Leemos el estado de la tabla

                // Determinamos qué acción vamos a hacer
                String accion = "ACTIVO".equals(estadoActual) ? "suspender" : "restaurar";

                int confirmacion = JOptionPane.showConfirmDialog(this,
                        "¿Estás seguro de que quieres " + accion + " el acceso de " + emailUsuario + "?",
                        "Confirmar Cambio de Estado", JOptionPane.YES_NO_OPTION);

                if (confirmacion == JOptionPane.YES_OPTION) {
                    ejecutarCambioEstado(idUsuario);
                }
            }
        });

        // Lógica al pulsar "Eliminar Usuario"
        itemEliminar.addActionListener(e -> {
            int filaSeleccionada = tablaUsuarios.getSelectedRow();
            if (filaSeleccionada != -1) {
                // Convertimos el índice visual al índice del modelo (por si la tabla está filtrada)
                int filaModelo = tablaUsuarios.convertRowIndexToModel(filaSeleccionada);
                Long idUsuario = (Long) modeloTabla.getValueAt(filaModelo, 0);
                String emailUsuario = (String) modeloTabla.getValueAt(filaModelo, 2);

                int confirmacion = JOptionPane.showConfirmDialog(this,
                        "¿Seguro que quieres eliminar a " + emailUsuario + "?",
                        "Confirmar Borrado", JOptionPane.YES_NO_OPTION);

                if (confirmacion == JOptionPane.YES_OPTION) {
                    ejecutarBorrado(idUsuario);
                }
            }
        });
        // --- EVENTOS ---
        btnRecargar.addActionListener(e -> cargarUsuariosDesdeAPI());

        // Carga inicial
        cargarUsuariosDesdeAPI();
    }

    private void cargarUsuariosDesdeAPI() {
        // Vaciamos la tabla antes de cargar
        modeloTabla.setRowCount(0);

        RetrofitClient.getApiService().obtenerUsuarios().enqueue(new Callback<List<UsuarioResponse>>() {
            @Override
            public void onResponse(Call<List<UsuarioResponse>> call, Response<List<UsuarioResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<UsuarioResponse> usuarios = response.body();
                    SwingUtilities.invokeLater(() -> {
                        for (UsuarioResponse u : usuarios) {
                            modeloTabla.addRow(new Object[]{
                                    u.getId(),
                                    u.getNombre(),
                                    u.getEmail(),
                                    u.getEstado(),
                                    u.getFechaRegistro()
                            });
                        }
                    });
                } else {
                    mostrarError("Error al cargar la lista de usuarios.");
                }
            }

            @Override
            public void onFailure(Call<List<UsuarioResponse>> call, Throwable t) {
                mostrarError("Error de conexión con el servidor.");
            }
        });
    }

    private void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }

    private void ejecutarBorrado(Long idUsuario) {
        RetrofitClient.getApiService().eliminarUsuario(idUsuario).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    JOptionPane.showMessageDialog(UsuariosPanel.this, "Usuario eliminado correctamente.");
                    cargarUsuariosDesdeAPI(); // Recargamos la tabla
                } else {
                    mostrarError("Error al eliminar. Código: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                mostrarError("Fallo de red al intentar eliminar.");
            }
        });
    }

    private void ejecutarCambioEstado(Long idUsuario) {
        RetrofitClient.getApiService().alternarEstadoUsuario(idUsuario).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String nuevoEstado = response.body().get("nuevoEstado");
                    JOptionPane.showMessageDialog(UsuariosPanel.this,
                            "Operación exitosa. El usuario ahora está: " + nuevoEstado,
                            "Estado Actualizado", JOptionPane.INFORMATION_MESSAGE);
                    cargarUsuariosDesdeAPI(); // Recargamos la tabla para ver el cambio visualmente
                } else {
                    mostrarError("Error al cambiar el estado. Código: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                mostrarError("Fallo de red al intentar cambiar el estado.");
            }
        });
    }
}