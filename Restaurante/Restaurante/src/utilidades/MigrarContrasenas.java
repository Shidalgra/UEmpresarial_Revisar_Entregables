package utilidades;

import conexion.OracleConexion;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class MigrarContrasenas {

    public static void main(String[] args) {
        System.out.println("🔄 Iniciando migración de contraseñas a Hash BCrypt...");

        String querySelect = "SELECT ID_EMPLEADO, USUARIO, PASS_HASH FROM EMPLEADOS";
        String queryUpdate = "UPDATE EMPLEADOS SET PASS_HASH = ? WHERE ID_EMPLEADO = ?";

        try (Connection conn = OracleConexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(querySelect);
             PreparedStatement pstmt = conn.prepareStatement(queryUpdate)) {

            int contador = 0;

            while (rs.next()) {
                int idEmpleado = rs.getInt("ID_EMPLEADO");
                String usuario = rs.getString("USUARIO");
                String passPlana = rs.getString("PASS_HASH");

                // Verificamos si la contraseña NO ha sido hasheada aún
                // (Los hashes de BCrypt siempre empiezan con $2a$, $2b$ o $2y$)
                if (passPlana != null && !passPlana.startsWith("$2")) {
                    
                    // 1. Convertimos el texto plano a Hash con Password4j
                    String passHash = Encriptador.encriptar(passPlana);

                    // 2. Preparamos la actualización
                    pstmt.setString(1, passHash);
                    pstmt.setInt(2, idEmpleado);
                    pstmt.executeUpdate();

                    contador++;
                    System.out.println("✔️ Usuario '" + usuario + "' migrado correctamente.");
                } else {
                    System.out.println("ℹ️ El usuario '" + usuario + "' ya tiene una contraseña hasheada. Omitiendo.");
                }
            }

            System.out.println("\n🎉 ¡Migración completada con éxito! Se actualizaron " + contador + " usuarios.");

        } catch (Exception e) {
            System.out.println("✖️ Error durante la migración: " + e.getMessage());
            e.printStackTrace();
        }
    }
}