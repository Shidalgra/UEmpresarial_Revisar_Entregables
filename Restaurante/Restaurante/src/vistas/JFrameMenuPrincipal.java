package vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import utilidades.Sesion;

public class JFrameMenuPrincipal extends JFrame {

    private JButton btnCerrarSesion;
    private JButton btnEmpleados;
    private JButton btnMesas;
    private JButton btnPedidos;
    private JButton btnPlatos;
    private JButton btnVentas;
    private JButton btnReportes;
    private JLabel MensajePantalla;

    public JFrameMenuPrincipal() {
        initComponents();
        aplicarPermisos();
        this.setSize(700, 470);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        setTitle("Menu principal - Bienvenido, " + Sesion.usuarioActual);
    }

    private void initComponents() {
        MensajePantalla = new JLabel();
        btnEmpleados = new JButton();
        btnMesas = new JButton();
        btnPedidos = new JButton();
        btnPlatos = new JButton();
        btnVentas = new JButton();
        btnReportes = new JButton();
        btnCerrarSesion = new JButton();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        MensajePantalla.setFont(new Font("Segoe UI", 1, 18));
        MensajePantalla.setHorizontalAlignment(SwingConstants.CENTER);
        MensajePantalla.setText("Restaurante Dunas");

        btnEmpleados.setText("Empleados");
        btnEmpleados.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnEmpleadosActionPerformed(evt);
            }
        });

        btnMesas.setText("Mesas");
        btnMesas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnMesasActionPerformed(evt);
            }
        });

        btnPedidos.setText("Pedidos");
        btnPedidos.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnPedidosActionPerformed(evt);
            }
        });

        btnPlatos.setText("Platos");
        btnPlatos.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnPlatosActionPerformed(evt);
            }
        });

        btnVentas.setText("Ventas");
        btnVentas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnVentasActionPerformed(evt);
            }
        });

        btnReportes.setText("Reportes");
        btnReportes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnReportesActionPerformed(evt);
            }
        });

        btnCerrarSesion.setText("Cerrar sesión");
        btnCerrarSesion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnCerrarSesionPerformed(evt);
            }
        });

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(MensajePantalla, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEmpleados, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnMesas, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnPedidos, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnPlatos, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnVentas, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnReportes, 0, GroupLayout.DEFAULT_SIZE,
                                160)
                        .addComponent(btnCerrarSesion, 0, GroupLayout.DEFAULT_SIZE,
                                160));

        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(25)
                                .addComponent(MensajePantalla)
                                .addGap(26)
                                .addComponent(btnEmpleados)
                                .addGap(18)
                                .addComponent(btnMesas)
                                .addGap(18)
                                .addComponent(btnPedidos)
                                .addGap(18)
                                .addComponent(btnPlatos)
                                .addGap(18)
                                .addComponent(btnVentas)
                                .addGap(18)
                                .addComponent(btnReportes)
                                .addGap(18)
                                .addComponent(btnCerrarSesion)
                                .addContainerGap(37, Short.MAX_VALUE)));

        pack();

    }

    

    private void btnCerrarSesionPerformed(ActionEvent evt) {
        Object[] Opciones = { "Sí", "No" };
        int respuesta = JOptionPane.showOptionDialog(this, "¿Desea cerrar sesión?", "Corfirmar salir",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, Opciones, Opciones[1]);
        if (respuesta == JOptionPane.YES_OPTION) {
            this.dispose();
            new JFrameLogin().setVisible(true);
        }
    }

    private void btnEmpleadosActionPerformed(ActionEvent evt) {

        new JFrameEmpleados().setVisible(true);
        this.dispose();
    }

    private void btnMesasActionPerformed(ActionEvent evt) {

        new JFrameMesas().setVisible(true);
        this.dispose();
    }

    private void btnPedidosActionPerformed(ActionEvent evt) {

        new JFramePedidos().setVisible(true);
        this.dispose();
    }

    private void btnPlatosActionPerformed(ActionEvent evt) {

        new JFramePlatos().setVisible(true);
        this.dispose();
    }

    private void btnReportesActionPerformed(ActionEvent evt) {

        new JFrameReportes().setVisible(true);
        this.dispose();
    }

    private void btnVentasActionPerformed(ActionEvent evt) {

        new JFrameDetallePedido().setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JFrameMenuPrincipal().setVisible(true);
            }
        });
    }

    private void aplicarPermisos() {
        btnEmpleados.setEnabled(Sesion.puedeAcceder("EMPLEADOS"));
        btnMesas.setEnabled(Sesion.puedeAcceder("MESAS"));
        btnPedidos.setEnabled(Sesion.puedeAcceder("PEDIDOS"));
        btnPlatos.setEnabled(Sesion.puedeAcceder("PLATOS"));
        btnVentas.setEnabled(Sesion.puedeAcceder("VENTAS"));
        btnReportes.setEnabled(Sesion.puedeAcceder("REPORTES"));
    }
}