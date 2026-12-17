
package vistas;

import controladores.MesasDAO;
import controladores.EmpleadosDAO;
import modelos.Mesa;
import utilidades.Sesion;
import modelos.Empleado;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class JFrameMesas extends JFrame {

    private JTextField txtIdMesa;
    private JComboBox<Empleado> cmbEmpleado;

    private JTable tblMesas;

    private JButton btnCrear;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;

    private final String esquema = "usr_restaurante";

    private final MesasDAO mesasDAO = new MesasDAO(esquema);
    private final EmpleadosDAO empleadosDAO = new EmpleadosDAO(esquema);

    public JFrameMesas() {

        setTitle("Gestión de Mesas");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        inicializarComponentes();

        if (!Sesion.puedeEditar("MESAS")) {
            btnCrear.setEnabled(false);
            btnActualizar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
        cargarEmpleados();
        cargarMesasEnTabla();
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout(15, 15));

        // TITULO
        JLabel lblTitulo = new JLabel("GESTIÓN DE MESAS");

        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10));

        add(lblTitulo, BorderLayout.NORTH);

        // CAMPOS
        txtIdMesa = new JTextField();
        txtIdMesa.setEditable(false);
        txtIdMesa.setBackground(new Color(230, 230, 230));

        cmbEmpleado = new JComboBox<>();

        // FORMULARIO SUPERIOR
        JPanel panelFormulario = new JPanel(
                new GridLayout(2, 4, 12, 15));

        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Datos de la mesa"),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        panelFormulario.add(new JLabel("ID Mesa:"));
        panelFormulario.add(txtIdMesa);

        panelFormulario.add(new JLabel("Empleado asignado:"));
        panelFormulario.add(cmbEmpleado);

        // ESPACIOS PARA MANTENER LA DISTRIBUCIÓN
        panelFormulario.add(new JLabel(""));
        panelFormulario.add(new JLabel(""));
        panelFormulario.add(new JLabel(""));
        panelFormulario.add(new JLabel(""));

        // TABLA INFERIOR
        tblMesas = new JTable();

        tblMesas.setRowHeight(25);
        tblMesas.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tblMesas.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        tblMesas.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollTabla = new JScrollPane(tblMesas);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder("Lista de mesas"));

        // PANEL CENTRAL VERTICAL
        JPanel panelCentral = new JPanel(
                new BorderLayout(15, 15));

        panelCentral.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 0, 15));

        panelCentral.add(panelFormulario, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // BOTONES
        btnCrear = new JButton("Crear");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        btnSalir = new JButton("Atrás");

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 15));

        panelBotones.add(btnCrear);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.SOUTH);

        // EVENTOS
        btnCrear.addActionListener(e -> crearMesa());
        btnActualizar.addActionListener(e -> actualizarMesa());
        btnEliminar.addActionListener(e -> eliminarMesa());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnSalir.addActionListener(e -> salir());

        tblMesas.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tblMesas.getSelectedRow() != -1) {

                cargarDatosSeleccionados();
            }
        });
    }

    // CARGAR EMPLEADOS EN EL COMBOBOX
    private void cargarEmpleados() {

        cmbEmpleado.removeAllItems();

        List<Empleado> empleados = empleadosDAO.listarEmpleados();

        for (Empleado empleado : empleados) {
            cmbEmpleado.addItem(empleado);
        }

        if (cmbEmpleado.getItemCount() > 0) {
            cmbEmpleado.setSelectedIndex(-1);
        } else {
            System.out.println("No hay empleados disponibles para asignar.");
        }
    }

    // CARGAR MESAS EN LA TABLA
    private void cargarMesasEnTabla() {

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[] {
                        "ID Mesa",
                        "ID Empleado",
                        "Empleado Asignado"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Mesa> mesas = mesasDAO.listarMesas();

        for (Mesa mesa : mesas) {

            modelo.addRow(new Object[] {
                    mesa.getIdMesa(),
                    mesa.getIdEmpleado(),
                    mesa.getNombreEmpleado()
            });
        }

        tblMesas.setModel(modelo);
    }

    // CARGAR DATOS DE LA MESA SELECCIONADA
    private void cargarDatosSeleccionados() {

        int fila = tblMesas.getSelectedRow();

        if (fila == -1) {
            return;
        }

        txtIdMesa.setText(
                tblMesas.getValueAt(fila, 0).toString());

        int idEmpleado = Integer.parseInt(
                tblMesas.getValueAt(fila, 1).toString());

        seleccionarEmpleado(idEmpleado);
    }

    // SELECCIONAR EMPLEADO EN EL COMBOBOX
    private void seleccionarEmpleado(int idEmpleado) {

        for (int i = 0; i < cmbEmpleado.getItemCount(); i++) {

            Empleado empleado = cmbEmpleado.getItemAt(i);

            if (empleado.getIdEmpleado() == idEmpleado) {

                cmbEmpleado.setSelectedIndex(i);
                return;
            }
        }

        cmbEmpleado.setSelectedIndex(-1);
    }

    // OBTENER DATOS DEL FORMULARIO
    private Mesa obtenerDatosFormulario() {

        Mesa mesa = new Mesa();

        Empleado empleado = (Empleado) cmbEmpleado.getSelectedItem();

        if (empleado != null) {
            mesa.setIdEmpleado(empleado.getIdEmpleado());
        } else {
            mesa.setIdEmpleado(0);
        }

        return mesa;
    }

    // VALIDAR EMPLEADO
    private boolean validarEmpleado() {

        if (cmbEmpleado.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un empleado para asignar a la mesa.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);

            return false;
        }

        return true;
    }

    // CREAR MESA
    private void crearMesa() {

        if (!validarEmpleado()) {
            return;
        }

        Mesa mesa = obtenerDatosFormulario();

        if (mesasDAO.agregarMesa(mesa)) {

            JOptionPane.showMessageDialog(
                    this, "Mesa creada correctamente.");

            limpiarCampos();
            cargarMesasEnTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo crear la mesa. Revisa la consola.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ACTUALIZAR MESA
    private void actualizarMesa() {

        if (txtIdMesa.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Selecciona una mesa de la tabla.");

            return;
        }

        if (!validarEmpleado()) {
            return;
        }

        Mesa mesa = obtenerDatosFormulario();

        mesa.setIdMesa(Integer.parseInt(txtIdMesa.getText()));

        if (mesasDAO.actualizarMesa(mesa)) {

            JOptionPane.showMessageDialog(
                    this, "Mesa actualizada correctamente.");

            limpiarCampos();
            cargarMesasEnTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo actualizar la mesa. Revisa la consola.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ELIMINAR MESA
    private void eliminarMesa() {

        if (txtIdMesa.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Selecciona una mesa de la tabla.");

            return;
        }

        int idMesa = Integer.parseInt(txtIdMesa.getText());

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar la mesa " + idMesa + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            if (mesasDAO.eliminarMesa(idMesa)) {

                JOptionPane.showMessageDialog(
                        this, "Mesa eliminada correctamente.");

                limpiarCampos();
                cargarMesasEnTabla();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No se pudo eliminar la mesa. Puede estar relacionada con otros registros.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // LIMPIAR CAMPOS
    private void limpiarCampos() {

        txtIdMesa.setText("");
        cmbEmpleado.setSelectedIndex(-1);

        tblMesas.clearSelection();
    }

    // REGRESAR AL MENÚ
    private void salir() {

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas regresar al menú principal?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            dispose();
            new JFrameMenuPrincipal().setVisible(true);
        }
    }

    // MAIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new JFrameMesas().setVisible(true);
        });
    }
}
