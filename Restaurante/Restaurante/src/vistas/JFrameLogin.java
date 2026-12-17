package vistas;

import controladores.LoginDAO;
import javax.swing.*;
import java.util.logging.*;
import modelos.Empleado;
import utilidades.Sesion;

public class JFrameLogin extends JFrame {

    private JButton btnIngresar;
    private JButton btnSalir;
    private JLabel lblContraseña;
    private JLabel lblMensaje;
    private JLabel lblUsuairo;
    private JPasswordField txtPassword;
    private JTextField txtUsuario;


    public JFrameLogin() {
        initComponents();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        setTitle("Bienvenido");
    }

    private void initComponents() {

        lblUsuairo = new JLabel();
        lblContraseña = new JLabel();
        txtUsuario = new JTextField();
        btnIngresar = new JButton();
        btnSalir = new JButton();
        lblMensaje = new JLabel();
        txtPassword = new JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblUsuairo.setText("Usuario:");

        lblContraseña.setText("Contraseña:");

        btnIngresar.setText("Ingresar");

        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        btnSalir.setText("Salir");
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        lblMensaje.setHorizontalAlignment(SwingConstants.CENTER);

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap(91, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addGroup(layout
                                                        .createParallelGroup(GroupLayout.Alignment.TRAILING)
                                                        .addComponent(lblContraseña)
                                                        .addComponent(lblUsuairo))
                                                .addGap(29, 29, 29)
                                                .addGroup(layout
                                                        .createParallelGroup(GroupLayout.Alignment.LEADING,
                                                                false)
                                                        .addComponent(txtUsuario, GroupLayout.DEFAULT_SIZE,
                                                                129, Short.MAX_VALUE)
                                                        .addComponent(txtPassword)))
                                        .addGroup(layout.createSequentialGroup()
                                                .addGap(65, 65, 65)
                                                .addGroup(layout
                                                        .createParallelGroup(GroupLayout.Alignment.LEADING,
                                                                false)
                                                        .addComponent(btnSalir, GroupLayout.DEFAULT_SIZE,
                                                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(btnIngresar))))
                                .addGap(88, 88, 88))
                        .addGroup(layout.createSequentialGroup()
                                .addGap(81, 81, 81)
                                .addComponent(lblMensaje, GroupLayout.PREFERRED_SIZE, 221,
                                        GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(98, Short.MAX_VALUE)));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(61, 61, 61)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblUsuairo)
                                        .addComponent(txtUsuario, GroupLayout.PREFERRED_SIZE,
                                                GroupLayout.DEFAULT_SIZE,
                                                GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblContraseña)
                                        .addComponent(txtPassword, GroupLayout.PREFERRED_SIZE,
                                                GroupLayout.DEFAULT_SIZE,
                                                GroupLayout.PREFERRED_SIZE))
                                .addGap(38, 38, 38)
                                .addComponent(btnIngresar)
                                .addGap(18, 18, 18)
                                .addComponent(btnSalir)
                                .addGap(36, 36, 36)
                                .addComponent(lblMensaje)
                                .addContainerGap(39, Short.MAX_VALUE)));
        pack();
    }

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        Empleado emp = LoginDAO.validarLogin(usuario, pass);

        if (emp != null) {
            Sesion.setUsuarioActual(emp.getNombre());
            Sesion.puestoActual = emp.getPuesto();

            JOptionPane.showMessageDialog(this, "Bienvenido " + emp.getNombre() + " (" + emp.getPuesto() + ")");
            new JFrameMenuPrincipal().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
            lblMensaje.setText("Vuelva a intentarlo");
        }
    }

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea salir?", "Cerrando ventana",
                JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            this.dispose();
        }
    }

    public static void main(String args[]) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) { // ja.util.logging
            Logger.getLogger(JFrameLogin.class.getName()).log(Level.SEVERE, null,
                    ex);
        } catch (InstantiationException ex) {
            Logger.getLogger(JFrameLogin.class.getName()).log(Level.SEVERE, null,
                    ex);
        } catch (IllegalAccessException ex) {
            Logger.getLogger(JFrameLogin.class.getName()).log(Level.SEVERE, null,
                    ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            Logger.getLogger(JFrameLogin.class.getName()).log(Level.SEVERE, null,
                    ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JFrameLogin().setVisible(true);
            }
        });
    }
}