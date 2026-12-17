package controladores;

import conexion.OracleConexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelos.Empleado;
import utilidades.Encriptador;

public class LoginDAO {

    public static Empleado validarLogin(String usuario, String pass) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Empleado empleado = null;

        try {
            conn = OracleConexion.conectar();

            String sql = "SELECT USUARIO, PASS_HASH, NOMBRE, PUESTO "
                    + "FROM EMPLEADOS "
                    + "WHERE USUARIO = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, usuario);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                String hashBD = rs.getString("PASS_HASH");

                if (Encriptador.verificar(pass, hashBD)) {
                    empleado = new Empleado();
                    empleado.setUsuario(rs.getString("USUARIO"));
                    empleado.setNombre(rs.getString("NOMBRE"));
                    empleado.setPuesto(rs.getString("PUESTO"));
                } else {
                    System.out.println("Contraseña incorrecta.");
                }
            } else {
                System.out.println("El usuario no existe.");
            }

        } catch (SQLException e) {
            System.out.println("Error al validar el login: " + e.getMessage());
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (pstmt != null)
                    pstmt.close();
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return empleado;
    }
}