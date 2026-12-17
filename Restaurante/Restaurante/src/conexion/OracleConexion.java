package conexion;

import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class OracleConexion {

    // Datos de acceso a la base de datos de Oracle (la ruta local, el usuario y la clave)
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/PDB_RESTAURANTE";
    private static final String USER = "USR_RESTAURANTE";
    private static final String PASSWORD = "1234567";

    // Método principal para conectarnos a la base de datos
    public static Connection conectar() {
        Connection conexion = null;
        try {
            // Aquí cargamos el driver de Oracle para que Java sepa cómo comunicarse con la BD
            Class.forName("oracle.jdbc.OracleDriver");
            // Intentamos hacer la conexión usando la URL, el usuario y la contraseña de arriba
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("\t\t✔️ Conexión exitosa a Oracle - \n \t\t\tRestaurante Dunas\n");
        } catch (ClassNotFoundException e) {
            // Si no encuentra el archivo .jar del driver de Oracle, cae aquí
            System.out.println("✖️ No se encontró el driver de Oracle");
        } catch (SQLException e) {
            // Si la clave falla o la base de datos está apagada, muestra este error
            System.out.println("✖️ Error al conectar a Oracle: " + e.getMessage());
        }
        return conexion; // Devolvemos la conexión lista para usarse (o null si falló)
    }

    // Una prueba rápida para ver si podemos leer los platos del restaurante
    public static void ejecutarPruebaDeConexion() {
        Connection conn = conectar(); // Llamamos al método de arriba para conectarnos

        if (conn != null) { // Si la conexión se abrió bien...
            Statement stmt = null;
            ResultSet rs = null;
            try {
                stmt = conn.createStatement();
                // Consultamos todos los registros de la tabla PLATOS
                rs = stmt.executeQuery("SELECT * FROM PLATOS");

                // Recorremos fila por fila los resultados que nos devolvió la base de datos
                while (rs.next()) {
                    int idPlato = rs.getInt("ID_PLATO");
                    String nombre = rs.getString("NOMBRE");
                    double precio = rs.getDouble("PRECIO");
                    // Imprimimos en consola cada plato ordenado
                    System.out.println("ID: " + idPlato + ", Plato: " + nombre + ", Precio: " + precio);
                }
            } catch (SQLException e) {
                System.out.println("✖️ Error al ejecutar la consulta: " + e.getMessage());
            } finally {
                // Cerramos todo al terminar para no dejar conexiones abiertas consumiendo memoria
                cerrar(rs, stmt, conn);
            }
        }
    }


    /** Un método auxiliar para cerrar los recursos JDBC ordenadamente y no repetir código. */
    private static void cerrar(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) {
                rs.close(); // Cerramos el lector de resultados
            }
            if (stmt != null) {
                stmt.close(); // Cerramos la sentencia SQL
            }
            if (conn != null) {
                conn.close(); // Cerramos la conexión con Oracle
            }
        } catch (SQLException e) {
            System.out.println("✖️ Error al cerrar recursos: " + e.getMessage());
        }
    }
}