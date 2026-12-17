package vistas;

import controladores.PlatosDAO;
import modelos.Plato;
import utilidades.Sesion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class JFramePlatos extends JFrame {
    private final String esquema = "USR_RESTAURANTE";
    private final PlatosDAO dao = new PlatosDAO(esquema);
    private JTextField txtId, txtNombre, txtPrecio;
    private JTable tabla;
    private DefaultTableModel modelo;

    public JFramePlatos() {
        setTitle("Gestión de Platos");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        construir();
        cargarTabla();
    }

    private void construir() {
        setLayout(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("GESTIÓN DE PLATOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo, BorderLayout.NORTH);

        JPanel arriba = new JPanel(new GridLayout(2, 3, 10, 10));
        arriba.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        txtId = new JTextField(); txtId.setEditable(false);
        txtNombre = new JTextField(); txtPrecio = new JTextField();
        arriba.add(new JLabel("ID Plato:")); arriba.add(new JLabel("Nombre:")); arriba.add(new JLabel("Precio:"));
        arriba.add(txtId); arriba.add(txtNombre); arriba.add(txtPrecio);
        modelo = new DefaultTableModel(new String[]{"ID Plato", "Nombre", "Precio"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int r = tabla.getSelectedRow();
                txtId.setText(modelo.getValueAt(r, 0).toString());
                txtNombre.setText(modelo.getValueAt(r, 1).toString());
                txtPrecio.setText(modelo.getValueAt(r, 2).toString());
            }
        });
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        centro.add(arriba, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        JButton crear = new JButton("Crear"), actualizar = new JButton("Actualizar");
        JButton eliminar = new JButton("Eliminar"), limpiar = new JButton("Limpiar");
        JButton atras = new JButton("Atrás");
        botones.add(crear); botones.add(actualizar); botones.add(eliminar); botones.add(limpiar); botones.add(atras);
        add(botones, BorderLayout.PAGE_END);

        // Permisos: el mesero solo puede consultar
        if (!Sesion.puedeEditar("PLATOS")) {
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

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Plato p : dao.listarPlatos())
            modelo.addRow(new Object[]{p.getIdPlato(), p.getNombre(), p.getPrecio()});
    }

    private Plato leerFormulario() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) throw new IllegalArgumentException("Escriba el nombre del plato.");
        double precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
        if (precio < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        Plato p = new Plato();
        p.setNombre(nombre); p.setPrecio(precio);
        if (!txtId.getText().isEmpty()) p.setIdPlato(Integer.parseInt(txtId.getText()));
        return p;
    }

    private void crear() {
        try {
            if (dao.agregarPlato(leerFormulario())) { mensaje("Plato registrado."); cargarTabla(); limpiar(); }
            else mensaje("No se pudo registrar el plato.");
        } catch (Exception ex) { mensaje(ex.getMessage()); }
    }

    private void actualizar() {
        try {
            if (txtId.getText().isEmpty()) { mensaje("Seleccione un plato."); return; }
            if (dao.actualizarPlato(leerFormulario())) { mensaje("Plato actualizado."); cargarTabla(); limpiar(); }
            else mensaje("No se pudo actualizar el plato.");
        } catch (Exception ex) { mensaje(ex.getMessage()); }
    }

    private void eliminar() {
        if (txtId.getText().isEmpty()) { mensaje("Seleccione un plato."); return; }
        int op = JOptionPane.showConfirmDialog(this, "¿Eliminar el plato seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION && dao.eliminarPlato(Integer.parseInt(txtId.getText()))) {
            cargarTabla(); limpiar();
        } else if (op == JOptionPane.YES_OPTION) mensaje("No se pudo eliminar. Revise si el plato tiene detalles asociados.");
    }

    private void limpiar() { txtId.setText(""); txtNombre.setText(""); txtPrecio.setText(""); tabla.clearSelection(); }
    private void mensaje(String s) { JOptionPane.showMessageDialog(this, s); }

    private void volverMenu() {
        new JFrameMenuPrincipal().setVisible(true);
        dispose();
    }
}
