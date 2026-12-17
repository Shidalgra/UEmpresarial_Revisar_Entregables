package vistas;

import controladores.EmpleadosDAO;
import modelos.Empleado;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class JFrameEmpleados extends JFrame {

    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextField txtPuesto;
    private JTextField txtUsuario;
    private JPasswordField txtPass;
    private JCheckBox chkCambiarPass;

    private JTable tblEmpleados;

    private JButton btnCrear;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;

    private final String esquema = "usr_restaurante";
    private final EmpleadosDAO dao = new EmpleadosDAO(esquema);

    public JFrameEmpleados() {

        setTitle("Gestión de Empleados");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        inicializarComponentes();
        cargarEmpleadosEnTabla();
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout(15, 15));

        // TITULO
        JLabel lblTitulo = new JLabel("GESTIÓN DE EMPLEADOS");

        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10));

        add(lblTitulo, BorderLayout.NORTH);

        // CAMPOS
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        txtCorreo = new JTextField();
        txtTelefono = new JTextField();
        txtPuesto = new JTextField();
        txtUsuario = new JTextField();
        txtPass = new JPasswordField();
        chkCambiarPass = new JCheckBox("Cambiar contraseña");
        chkCambiarPass.addActionListener(e -> actualizarEstadoPass());

        // FORMULARIO SUPERIOR
        JPanel panelFormulario = new JPanel(new GridLayout(4, 4, 12, 12));

        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Datos del empleado"),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Apellido:"));
        panelFormulario.add(txtApellido);

        panelFormulario.add(new JLabel("Correo:"));
        panelFormulario.add(txtCorreo);

        panelFormulario.add(new JLabel("Teléfono:"));
        panelFormulario.add(txtTelefono);

        panelFormulario.add(new JLabel("Puesto:"));
        panelFormulario.add(txtPuesto);

        panelFormulario.add(new JLabel("Usuario:"));
        panelFormulario.add(txtUsuario);

        panelFormulario.add(new JLabel("Contraseña:"));
        panelFormulario.add(txtPass);

        // ESPACIOS RESTANTES
        panelFormulario.add(chkCambiarPass);
        panelFormulario.add(new JLabel(""));
        actualizarEstadoPass();

        // TABLA INFERIOR
        tblEmpleados = new JTable();

        tblEmpleados.setRowHeight(25);
        tblEmpleados.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tblEmpleados.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        tblEmpleados.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollTabla = new JScrollPane(tblEmpleados);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder("Lista de empleados"));

        // PANEL CENTRAL VERTICAL
        JPanel panelCentral = new JPanel(new BorderLayout(15, 15));

        panelCentral.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 0, 15));

        panelCentral.add(panelFormulario, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // BOTONES INFERIORES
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
        btnCrear.addActionListener(e -> crearEmpleado());
        btnActualizar.addActionListener(e -> actualizarEmpleado());
        btnEliminar.addActionListener(e -> eliminarEmpleado());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnSalir.addActionListener(e -> salir());

        tblEmpleados.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && tblEmpleados.getSelectedRow() != -1) {

                cargarDatosSeleccionados();
            }
        });
    }

    // CARGAR TABLA
    private void cargarEmpleadosEnTabla() {

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[] {
                        "ID", "Nombre", "Apellido", "Correo",
                        "Teléfono", "Puesto", "Usuario", "Contraseña"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Empleado emp : dao.listarEmpleados()) {

            modelo.addRow(new Object[] {
                    emp.getIdEmpleado(),
                    emp.getNombre(),
                    emp.getApellido(),
                    emp.getCorreo(),
                    emp.getTelefono(),
                    emp.getPuesto(),
                    emp.getUsuario(),
                    "••••••••"
            });
        }

        tblEmpleados.setModel(modelo);
    }

    // SELECCIONAR EMPLEADO
    private void cargarDatosSeleccionados() {

        int fila = tblEmpleados.getSelectedRow();

        if (fila == -1) {
            return;
        }

        txtNombre.setText(tblEmpleados.getValueAt(fila, 1).toString());
        txtApellido.setText(tblEmpleados.getValueAt(fila, 2).toString());
        txtCorreo.setText(tblEmpleados.getValueAt(fila, 3).toString());
        txtTelefono.setText(tblEmpleados.getValueAt(fila, 4).toString());
        txtPuesto.setText(tblEmpleados.getValueAt(fila, 5).toString());
        txtUsuario.setText(tblEmpleados.getValueAt(fila, 6).toString());

        chkCambiarPass.setSelected(false);
        txtPass.setText("");
        actualizarEstadoPass();
    }

    // Al crear la contraseña es obligatoria; al actualizar solo se cambia si se marca la opción.
    private void actualizarEstadoPass() {

        boolean editando = tblEmpleados != null
                && tblEmpleados.getSelectedRow() != -1;

        chkCambiarPass.setEnabled(editando);

        if (!editando) {
            chkCambiarPass.setSelected(false);
        }

        txtPass.setEnabled(!editando || chkCambiarPass.isSelected());

        if (!txtPass.isEnabled()) {
            txtPass.setText("");
        }
    }

    // VALIDAR
    private boolean validarCampos(boolean requierePass) {

        if (txtNombre.getText().trim().isEmpty()
                || txtApellido.getText().trim().isEmpty()
                || txtCorreo.getText().trim().isEmpty()
                || txtTelefono.getText().trim().isEmpty()
                || txtPuesto.getText().trim().isEmpty()
                || txtUsuario.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Completa todos los campos.");

            return false;
        }

        if (requierePass && new String(txtPass.getPassword()).trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Escribe la contraseña.");

            return false;
        }

        return true;
    }

    // OBTENER DATOS
    private Empleado obtenerDatosFormulario() {

        Empleado emp = new Empleado();

        emp.setNombre(txtNombre.getText().trim());
        emp.setApellido(txtApellido.getText().trim());
        emp.setCorreo(txtCorreo.getText().trim());
        emp.setTelefono(txtTelefono.getText().trim());
        emp.setPuesto(txtPuesto.getText().trim());
        emp.setUsuario(txtUsuario.getText().trim());
        emp.setPass(new String(txtPass.getPassword()));

        return emp;
    }

    // CREAR
    private void crearEmpleado() {

        if (!validarCampos(true)) {
            return;
        }

        Empleado emp = obtenerDatosFormulario();

        if (dao.agregarEmpleado(emp)) {

            JOptionPane.showMessageDialog(
                    this, "Empleado creado correctamente.");

            limpiarCampos();
            cargarEmpleadosEnTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this, "No se pudo crear el empleado. Revisa la consola.");
        }
    }

    // ACTUALIZAR
    private void actualizarEmpleado() {

        int fila = tblEmpleados.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this, "Selecciona un empleado de la tabla.");

            return;
        }

        if (!validarCampos(chkCambiarPass.isSelected())) {
            return;
        }

        int id = Integer.parseInt(
                tblEmpleados.getValueAt(fila, 0).toString());

        Empleado emp = obtenerDatosFormulario();
        emp.setIdEmpleado(id);

        if (dao.actualizarEmpleado(emp)) {

            JOptionPane.showMessageDialog(
                    this, "Empleado actualizado correctamente.");

            limpiarCampos();
            cargarEmpleadosEnTabla();

        } else {

            JOptionPane.showMessageDialog(
                    this, "No se pudo actualizar el empleado. Revisa la consola.");
        }
    }

    // ELIMINAR
    private void eliminarEmpleado() {

        int fila = tblEmpleados.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this, "Selecciona un empleado de la tabla.");

            return;
        }

        int id = Integer.parseInt(
                tblEmpleados.getValueAt(fila, 0).toString());

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar este empleado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            if (dao.eliminarEmpleado(id)) {

                JOptionPane.showMessageDialog(
                        this, "Empleado eliminado correctamente.");

                limpiarCampos();
                cargarEmpleadosEnTabla();

            } else {

                JOptionPane.showMessageDialog(
                        this, "No se pudo eliminar el empleado.");
            }
        }
    }

    // LIMPIAR
    private void limpiarCampos() {

        txtNombre.setText("");
        txtApellido.setText("");
        txtCorreo.setText("");
        txtTelefono.setText("");
        txtPuesto.setText("");
        txtUsuario.setText("");
        txtPass.setText("");
        chkCambiarPass.setSelected(false);

        tblEmpleados.clearSelection();
        actualizarEstadoPass();
    }

    // SALIR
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

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new JFrameEmpleados().setVisible(true);
        });
    }
}
