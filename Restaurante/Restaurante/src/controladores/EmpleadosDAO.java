
package controladores;

import conexion.OracleConexion;
import modelos.Empleado;
import com.password4j.Password;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadosDAO {

    private final String esquema;

    public EmpleadosDAO(String esquema) {
        this.esquema = esquema.toUpperCase();
    }

    // LISTAR EMPLEADOS
    public List<Empleado> listarEmpleados() {

        List<Empleado> lista = new ArrayList<>();

        String sql = "SELECT ID_EMPLEADO, NOMBRE, APELLIDO, "
                + "CORREO, TELEFONO, PUESTO, USUARIO "
                + "FROM " + esquema + ".EMPLEADOS "
                + "ORDER BY ID_EMPLEADO";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Empleado emp = new Empleado();

                emp.setIdEmpleado(rs.getInt("ID_EMPLEADO"));
                emp.setNombre(rs.getString("NOMBRE"));
                emp.setApellido(rs.getString("APELLIDO"));
                emp.setCorreo(rs.getString("CORREO"));
                emp.setTelefono(rs.getString("TELEFONO"));
                emp.setPuesto(rs.getString("PUESTO"));
                emp.setUsuario(rs.getString("USUARIO"));

                lista.add(emp);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar empleados: " + e.getMessage());
        }

        return lista;
    }

    // AGREGAR EMPLEADO
    public boolean agregarEmpleado(Empleado empleado) {

        String sql = "INSERT INTO " + esquema
                + ".EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, "
                + "PUESTO, USUARIO, PASS_HASH) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String hash = Password.hash(empleado.getPass())
                    .withBcrypt()
                    .getResult();

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getApellido());
            ps.setString(3, empleado.getCorreo());
            ps.setString(4, empleado.getTelefono());
            ps.setString(5, empleado.getPuesto());
            ps.setString(6, empleado.getUsuario());
            ps.setString(7, hash);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al agregar empleado: " + e.getMessage());
            return false;
        }
    }

    // ACTUALIZAR EMPLEADO
    public boolean actualizarEmpleado(Empleado empleado) {

        boolean cambiarPass = empleado.getPass() != null
                && !empleado.getPass().trim().isEmpty();

        String sql;

        if (cambiarPass) {

            sql = "UPDATE " + esquema
                    + ".EMPLEADOS SET NOMBRE = ?, APELLIDO = ?, "
                    + "CORREO = ?, TELEFONO = ?, PUESTO = ?, "
                    + "USUARIO = ?, PASS_HASH = ? "
                    + "WHERE ID_EMPLEADO = ?";

        } else {

            sql = "UPDATE " + esquema
                    + ".EMPLEADOS SET NOMBRE = ?, APELLIDO = ?, "
                    + "CORREO = ?, TELEFONO = ?, PUESTO = ?, "
                    + "USUARIO = ? "
                    + "WHERE ID_EMPLEADO = ?";
        }

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getApellido());
            ps.setString(3, empleado.getCorreo());
            ps.setString(4, empleado.getTelefono());
            ps.setString(5, empleado.getPuesto());
            ps.setString(6, empleado.getUsuario());

            if (cambiarPass) {

                String hash = Password.hash(empleado.getPass())
                        .withBcrypt()
                        .getResult();

                ps.setString(7, hash);
                ps.setInt(8, empleado.getIdEmpleado());

            } else {

                ps.setInt(7, empleado.getIdEmpleado());
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar empleado: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR EMPLEADO
    public boolean eliminarEmpleado(int idEmpleado) {

        String sql = "DELETE FROM " + esquema
                + ".EMPLEADOS WHERE ID_EMPLEADO = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar empleado: " + e.getMessage());
            return false;
        }
    }
}
