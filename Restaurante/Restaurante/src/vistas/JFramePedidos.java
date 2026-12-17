
package vistas;

import controladores.PedidosDAO;
import modelos.Pedido;
import conexion.OracleConexion;
import utilidades.Sesion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class JFramePedidos extends JFrame {

    private final String esquema = "USR_RESTAURANTE";
    private final PedidosDAO dao = new PedidosDAO(esquema);

    private JTextField txtId, txtFecha;
    private JComboBox<MesaItem> cmbMesa;
    private JComboBox<String> cmbEstado;
    private JTable tabla;
    private DefaultTableModel modelo;

    private static class MesaItem {
        int id;

        MesaItem(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Mesa " + id;
        }
    }

    public JFramePedidos() {
        setTitle("Gestión de Pedidos");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construir();
        cargarMesas();
        cargarTabla();
    }

    private void construir() {

        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel(
                "GESTIÓN DE PEDIDOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        add(titulo, BorderLayout.NORTH);

        txtId = new JTextField();
        txtId.setEditable(false);

        txtFecha = new JTextField();
        txtFecha.setEditable(false);

        cmbMesa = new JComboBox<>();

        cmbEstado = new JComboBox<>(new String[]{
            "PENDIENTE", "EN_PROCESO",
            "COMPLETADO", "CANCELADO"
        });

        JPanel formulario = new JPanel(new GridLayout(2, 4, 12, 12));
        formulario.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        formulario.add(new JLabel("ID Pedido:"));
        formulario.add(new JLabel("Mesa:"));
        formulario.add(new JLabel("Fecha:"));
        formulario.add(new JLabel("Estado:"));

        formulario.add(txtId);
        formulario.add(cmbMesa);
        formulario.add(txtFecha);
        formulario.add(cmbEstado);

        modelo = new DefaultTableModel(
                new String[]{"ID Pedido", "ID Mesa", "Fecha", "Estado"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                int r = tabla.getSelectedRow();

                txtId.setText(modelo.getValueAt(r, 0).toString());

                seleccionarMesa(
                        Integer.parseInt(
                                modelo.getValueAt(r, 1).toString()));

                txtFecha.setText(
                        String.valueOf(modelo.getValueAt(r, 2)));

                cmbEstado.setSelectedItem(
                        modelo.getValueAt(r, 3).toString());
            }
        });

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 10, 15));

        centro.add(formulario, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();

        JButton crear = new JButton("Crear");
        JButton actualizar = new JButton("Actualizar");
        JButton eliminar = new JButton("Eliminar");
        JButton limpiar = new JButton("Limpiar");
        JButton atras = new JButton("Atrás");

        botones.add(crear);
        botones.add(actualizar);
        botones.add(eliminar);
        botones.add(limpiar);
        botones.add(atras);

        add(botones, BorderLayout.SOUTH);

        // Permisos: el mesero solo puede consultar
        if (!Sesion.puedeEditar("PEDIDOS")) {
            crear.setEnabled(false);
            actualizar.setEnabled(false);
            eliminar.setEnabled(false);
        }

        crear.addActionListener(e -> crear());
        actualizar.addActionListener(e -> actualizar());
        eliminar.addActionListener(e -> eliminar());
        limpiar.addActionListener(e -> limpiar());
        atras.addActionListener(e -> volverMenu());
    }

    private void cargarMesas() {

        cmbMesa.removeAllItems();

        String sql = "SELECT ID_MESA FROM "
                + esquema + ".MESAS ORDER BY ID_MESA";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cmbMesa.addItem(new MesaItem(rs.getInt("ID_MESA")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            mensaje("No se pudieron cargar las mesas.");
        }
    }

    private void seleccionarMesa(int id) {

        for (int i = 0; i < cmbMesa.getItemCount(); i++) {

            if (cmbMesa.getItemAt(i).id == id) {
                cmbMesa.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla() {

        modelo.setRowCount(0);

        for (Pedido p : dao.listarPedidos()) {

            modelo.addRow(new Object[]{
                p.getIdPedido(),
                p.getIdMesa(),
                p.getFecha(),
                p.getEstado()
            });
        }
    }

    private Pedido leer() {

        if (cmbMesa.getSelectedItem() == null) {
            throw new IllegalArgumentException(
                    "Seleccione una mesa.");
        }

        Pedido p = new Pedido();

        p.setIdMesa(
                ((MesaItem) cmbMesa.getSelectedItem()).id);

        p.setEstado((String) cmbEstado.getSelectedItem());

        if (!txtId.getText().isEmpty()) {
            p.setIdPedido(Integer.parseInt(txtId.getText()));
        }

        return p;
    }

    private void crear() {

        try {

            Pedido pedido = leer();

            if (dao.agregarPedido(pedido)) {

                mensaje("Pedido creado correctamente.");

                cargarTabla();
                limpiar();

            } else {
                mensaje("No se pudo crear el pedido.");
            }

        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    private void actualizar() {

        try {

            if (txtId.getText().isEmpty()) {
                mensaje("Seleccione un pedido de la tabla.");
                return;
            }

            Pedido pedido = leer();

            if (dao.actualizarPedido(pedido)) {

                mensaje("Pedido actualizado. Fecha renovada.");

                cargarTabla();
                limpiar();

            } else {
                mensaje("No se pudo actualizar el pedido.");
            }

        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    private void eliminar() {

        if (txtId.getText().isEmpty()) {
            mensaje("Seleccione un pedido.");
            return;
        }

        if (dao.tieneVenta(Integer.parseInt(txtId.getText()))) {
            mensaje("Este pedido ya tiene una venta registrada y no se puede eliminar.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar el pedido?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (opcion == JOptionPane.YES_OPTION) {

            int id = Integer.parseInt(txtId.getText());

            if (dao.eliminarPedido(id)) {
                mensaje("Pedido eliminado.");
                cargarTabla();
                limpiar();
            } else {
                mensaje("No se pudo eliminar el pedido.");
            }
        }
    }

    private void limpiar() {

        tabla.clearSelection();
        txtId.setText("");
        txtFecha.setText("");
        cmbMesa.setSelectedIndex(-1);
        cmbEstado.setSelectedItem("PENDIENTE");
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    private void volverMenu() {
        new JFrameMenuPrincipal().setVisible(true);
        dispose();
    }
}
