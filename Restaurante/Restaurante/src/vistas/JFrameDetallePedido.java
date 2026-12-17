
package vistas;

import controladores.DetallePedidoDAO;
import controladores.PedidosDAO;
import controladores.PlatosDAO;

import modelos.DetallePedido;
import modelos.Pedido;
import modelos.Plato;

import conexion.OracleConexion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class JFrameDetallePedido extends JFrame {

    private final String esquema = "USR_RESTAURANTE";

    private final DetallePedidoDAO dao =
            new DetallePedidoDAO(esquema);

    private final PedidosDAO pedidosDAO =
            new PedidosDAO(esquema);

    private final PlatosDAO platosDAO =
            new PlatosDAO(esquema);

    private JTextField txtIdPedido;
    private JTextField txtCantidad;
    private JTextField txtPrecio;

    private JComboBox<PedidoItem> cmbPedido;
    private JComboBox<MesaItem> cmbMesa;
    private JComboBox<Plato> cmbPlato;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JButton btnGuardar;

    private boolean pedidoNuevo = false;
    private boolean cargando = false;

    private static class PedidoItem {
        int id;

        PedidoItem(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Pedido " + id;
        }
    }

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

    public JFrameDetallePedido() {

        setTitle("Gestión de Pedidos");
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construir();

        cargarMesas();
        cargarPlatos();
        cargarPedidos();

        cambiarModo(false);
    }

    private void construir() {

        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel(
                "GESTIÓN DE VENTAS",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo, BorderLayout.NORTH);

        txtIdPedido = new JTextField();
        txtIdPedido.setEditable(false);

        txtCantidad = new JTextField();
        txtPrecio = new JTextField();

        cmbPedido = new JComboBox<>();
        cmbMesa = new JComboBox<>();
        cmbPlato = new JComboBox<>();

        JPanel formulario = new JPanel(
                new GridLayout(3, 4, 10, 10)
        );

        formulario.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        formulario.add(new JLabel("Pedido existente:"));
        formulario.add(cmbPedido);

        formulario.add(new JLabel("ID Pedido:"));
        formulario.add(txtIdPedido);

        formulario.add(new JLabel("Mesa para pedido nuevo:"));
        formulario.add(cmbMesa);

        formulario.add(new JLabel("Plato:"));
        formulario.add(cmbPlato);

        formulario.add(new JLabel("Cantidad:"));
        formulario.add(txtCantidad);

        formulario.add(new JLabel("Precio unitario:"));
        formulario.add(txtPrecio);

        modelo = new DefaultTableModel(
                new String[]{
                    "ID Pedido",
                    "ID Plato",
                    "Plato",
                    "Cantidad",
                    "Precio Unitario"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabla.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tabla.getSelectedRow() >= 0) {

                int fila = tabla.getSelectedRow();

                int idPlato = Integer.parseInt(
                        modelo.getValueAt(fila, 1).toString()
                );

                seleccionarPlato(idPlato);

                txtCantidad.setText(
                        modelo.getValueAt(fila, 3).toString()
                );

                txtPrecio.setText(
                        modelo.getValueAt(fila, 4).toString()
                );
            }
        });

        JPanel centro = new JPanel(
                new BorderLayout(10, 10)
        );

        centro.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 10, 15)
        );

        centro.add(formulario, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // ÚNICOS BOTONES DEL FORMULARIO
        JPanel botones = new JPanel();

        JButton btnNuevo = new JButton("Nuevo pedido");

        btnGuardar = new JButton("Guardar");

        JButton btnAtras = new JButton("Atrás");

        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnAtras);

        add(botones, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> nuevoPedido());
        btnGuardar.addActionListener(e -> guardar());
        btnAtras.addActionListener(e -> volverMenu());

        cmbPedido.addActionListener(e -> {
            if (!cargando && !pedidoNuevo) {
                cargarTabla();
            }
        });

        cmbPlato.addActionListener(e -> {
            if (cmbPlato.getSelectedItem() instanceof Plato) {
                Plato p = (Plato) cmbPlato.getSelectedItem();
                txtPrecio.setText(String.valueOf(p.getPrecio()));
            }
        });
    }

    private void cargarMesas() {

        cmbMesa.removeAllItems();

        String sql = "SELECT ID_MESA FROM "
                + esquema + ".MESAS ORDER BY ID_MESA";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cmbMesa.addItem(
                        new MesaItem(rs.getInt("ID_MESA"))
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            mensaje("No se pudieron cargar las mesas.");
        }
    }

    private void cargarPlatos() {

        cmbPlato.removeAllItems();

        for (Plato p : platosDAO.listarPlatos()) {
            cmbPlato.addItem(p);
        }
    }

    private void cargarPedidos() {

        cargando = true;

        cmbPedido.removeAllItems();

        for (Pedido p : pedidosDAO.listarPedidos()) {
            cmbPedido.addItem(
                    new PedidoItem(p.getIdPedido())
            );
        }

        if (cmbPedido.getItemCount() > 0) {
            cmbPedido.setSelectedIndex(
                    cmbPedido.getItemCount() - 1
            );
        }

        cargando = false;

        cargarTabla();
    }

    private void seleccionarPlato(int id) {

        for (int i = 0; i < cmbPlato.getItemCount(); i++) {

            if (cmbPlato.getItemAt(i).getIdPlato() == id) {
                cmbPlato.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarPedido(int id) {

        for (int i = 0; i < cmbPedido.getItemCount(); i++) {

            if (cmbPedido.getItemAt(i).id == id) {
                cmbPedido.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cambiarModo(boolean nuevo) {

        pedidoNuevo = nuevo;

        cmbPedido.setEnabled(!nuevo);
        cmbMesa.setEnabled(nuevo);

        btnGuardar.setEnabled(true);
    }

    private void nuevoPedido() {

        if (pedidoNuevo) {

            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Desea descartar el pedido nuevo?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );

            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }
        }

        modelo.setRowCount(0);

        cargando = true;
        cmbPedido.setSelectedIndex(-1);
        cargando = false;

        cmbMesa.setSelectedIndex(-1);
        cmbPlato.setSelectedIndex(-1);

        txtIdPedido.setText("Se genera al guardar");
        txtCantidad.setText("");
        txtPrecio.setText("");

        tabla.clearSelection();

        cambiarModo(true);
    }

    private DetallePedido leerDetalle() {

        if (cmbPlato.getSelectedItem() == null) {
            throw new IllegalArgumentException(
                    "Seleccione un plato."
            );
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(
                    txtCantidad.getText().trim()
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese una cantidad válida."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        double precio;

        try {
            precio = Double.parseDouble(
                    txtPrecio.getText().trim().replace(",", ".")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese un precio válido."
            );
        }

        if (precio < 0) {
            throw new IllegalArgumentException(
                    "El precio no puede ser negativo."
            );
        }

        Plato plato = (Plato) cmbPlato.getSelectedItem();

        DetallePedido d = new DetallePedido();

        d.setIdPlato(plato.getIdPlato());
        d.setNombrePlato(plato.getNombre());
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precio);

        return d;
    }

    // UN SOLO MÉTODO PARA CREAR, AGREGAR Y ACTUALIZAR
    private void guardar() {

        try {

            DetallePedido d = leerDetalle();

            // Crear pedido nuevo con su primer plato.
            if (pedidoNuevo) {

                if (cmbMesa.getSelectedItem() == null) {
                    mensaje("Seleccione una mesa.");
                    return;
                }

                MesaItem mesa = (MesaItem) cmbMesa.getSelectedItem();

                Pedido pedido = new Pedido();
                pedido.setIdMesa(mesa.id);
                pedido.setEstado("PENDIENTE");

                List<DetallePedido> detalles = new ArrayList<>();
                detalles.add(d);

                boolean guardado = pedidosDAO.guardarPedidoCompleto(
                        pedido, detalles
                );

                if (guardado) {

                    int idGenerado = pedido.getIdPedido();

                    cambiarModo(false);

                    cargarPedidos();
                    seleccionarPedido(idGenerado);
                    cargarTabla();

                    limpiarCampos();

                    mensaje("Pedido " + idGenerado
                            + " creado correctamente.");

                } else {
                    mensaje("No se pudo crear el pedido.");
                }

                return;
            }

            // Trabajar con un pedido existente.
            if (cmbPedido.getSelectedItem() == null) {
                mensaje("Seleccione un pedido o presione Nuevo pedido.");
                return;
            }

            int idPedido =
                    ((PedidoItem) cmbPedido.getSelectedItem()).id;

            d.setIdPedido(idPedido);

            int fila = tabla.getSelectedRow();

            if (fila >= 0) {

                // Las ventas registradas no se pueden modificar.
                mensaje("Las ventas registradas no se pueden modificar.\n"
                        + "Para agregar otro plato, deseleccione la fila de la tabla.");
                return;

            } else {

                // Agregar plato al pedido existente.
                // El registro lo hace el procedimiento almacenado.
                String resultado = dao.agregarDetalle(d);

                if ("OK".equals(resultado)) {

                    cargarTabla();
                    limpiarCampos();

                    mensaje("Plato agregado al pedido.");

                } else {
                    mensaje(resultado);
                }
            }

        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    private void cargarTabla() {

        modelo.setRowCount(0);

        if (cmbPedido.getSelectedItem() == null) {
            txtIdPedido.setText("");
            return;
        }

        int idPedido =
                ((PedidoItem) cmbPedido.getSelectedItem()).id;

        txtIdPedido.setText(String.valueOf(idPedido));

        for (DetallePedido d : dao.listarDetalles(idPedido)) {

            modelo.addRow(new Object[]{
                d.getIdPedido(),
                d.getIdPlato(),
                d.getNombrePlato(),
                d.getCantidad(),
                d.getPrecioUnitario()
            });
        }
    }

    private void limpiarCampos() {

        tabla.clearSelection();

        cmbPlato.setSelectedIndex(-1);

        txtCantidad.setText("");
        txtPrecio.setText("");
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    private void volverMenu() {
        new JFrameMenuPrincipal().setVisible(true);
        dispose();
    }
}
