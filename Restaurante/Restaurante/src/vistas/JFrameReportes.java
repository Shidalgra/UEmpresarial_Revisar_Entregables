package vistas;

import conexion.OracleConexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// Pantalla de reportes: muestra las vistas normales y materializadas de la base de datos.
public class JFrameReportes extends JFrame {

    private final String esquema = "USR_RESTAURANTE";

    // Cada reporte: texto que ve el usuario, nombre de la vista y si es materializada.
    private static class Reporte {
        final String titulo;
        final String vista;
        final boolean materializada;

        Reporte(String titulo, String vista, boolean materializada) {
            this.titulo = titulo;
            this.vista = vista;
            this.materializada = materializada;
        }

        @Override
        public String toString() {
            return titulo;
        }
    }

    private JComboBox<Reporte> cmbReporte;
    private JTable tabla;
    private JButton btnRefrescar;
    private JLabel lblInfo;

    public JFrameReportes() {
        setTitle("Reportes");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construir();
        cargarReporte();
    }

    private void construir() {

        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("REPORTES", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo, BorderLayout.NORTH);

        cmbReporte = new JComboBox<>(new Reporte[] {
                new Reporte("Detalle completo de pedidos",
                        "VW_DETALLE_PEDIDOS_COMPLETO", false),
                new Reporte("Carga de mesas por empleado",
                        "VW_CARGA_EMPLEADOS_MESAS", false),
                new Reporte("Resumen de pedidos por estado",
                        "VW_RESUMEN_ESTADO_PEDIDOS", false),
                new Reporte("Ventas por plato",
                        "MV_RESUMEN_VENTAS_PLATO", true),
                new Reporte("Resumen de auditoría",
                        "MV_AUDITORIA_RESUMEN", true)
        });

        btnRefrescar = new JButton("Actualizar datos");
        lblInfo = new JLabel(" ");

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        arriba.add(new JLabel("Reporte:"));
        arriba.add(cmbReporte);
        arriba.add(btnRefrescar);
        arriba.add(lblInfo);

        tabla = new JTable();
        tabla.setRowHeight(25);
        tabla.setEnabled(false); // solo lectura

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        centro.add(arriba, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        JButton atras = new JButton("Atrás");
        botones.add(atras);
        add(botones, BorderLayout.SOUTH);

        cmbReporte.addActionListener(e -> cargarReporte());
        btnRefrescar.addActionListener(e -> refrescar());
        atras.addActionListener(e -> volverMenu());
    }

    // Lee la vista elegida y la muestra en la tabla.
    private void cargarReporte() {

        Reporte r = (Reporte) cmbReporte.getSelectedItem();

        if (r == null) {
            return;
        }

        // En las vistas normales los datos ya están al día; las materializadas se actualizan con el botón.
        btnRefrescar.setEnabled(r.materializada);

        // El nombre sale de la lista fija de arriba, no del usuario.
        String sql = "SELECT * FROM " + esquema + "." + r.vista;

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();

            DefaultTableModel modelo = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (int i = 1; i <= columnas; i++) {
                modelo.addColumn(meta.getColumnLabel(i));
            }

            int filas = 0;

            while (rs.next()) {
                Object[] fila = new Object[columnas];
                for (int i = 1; i <= columnas; i++) {
                    fila[i - 1] = rs.getObject(i);
                }
                modelo.addRow(fila);
                filas++;
            }

            tabla.setModel(modelo);
            lblInfo.setText(filas + " registros");

        } catch (SQLException e) {
            tabla.setModel(new DefaultTableModel());
            lblInfo.setText(" ");
            JOptionPane.showMessageDialog(this,
                    "No se pudo leer " + r.vista + ":\n" + e.getMessage());
        }
    }

    // Vuelve a calcular una vista materializada con los datos actuales.
    private void refrescar() {

        Reporte r = (Reporte) cmbReporte.getSelectedItem();

        if (r == null || !r.materializada) {
            return;
        }

        try (Connection con = OracleConexion.conectar();
             CallableStatement cs = con.prepareCall("{call DBMS_MVIEW.REFRESH(?)}")) {

            cs.setString(1, esquema + "." + r.vista);
            cs.execute();

            cargarReporte();
            JOptionPane.showMessageDialog(this, "Datos actualizados.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar la vista:\n" + e.getMessage());
        }
    }

    private void volverMenu() {
        new JFrameMenuPrincipal().setVisible(true);
        dispose();
    }
}
