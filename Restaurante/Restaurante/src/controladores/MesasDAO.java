package controladores;

import conexion.OracleConexion;
import modelos.Mesa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MesasDAO {

    private final String esquema;

    public MesasDAO(String esquema) {
        this.esquema = esquema.toUpperCase();
    }

    // LISTAR MESAS
    public List<Mesa> listarMesas() {

        List<Mesa> lista = new ArrayList<>();

        String sql = "SELECT m.ID_MESA, m.ID_EMPLEADO, "
                + "e.NOMBRE, e.APELLIDO "
                + "FROM " + esquema + ".MESAS m "
                + "LEFT JOIN " + esquema + ".EMPLEADOS e "
                + "ON m.ID_EMPLEADO = e.ID_EMPLEADO "
                + "ORDER BY m.ID_MESA";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Mesa mesa = new Mesa();

                mesa.setIdMesa(rs.getInt("ID_MESA"));

                mesa.setIdEmpleado(rs.getInt("ID_EMPLEADO"));

                String nombre = rs.getString("NOMBRE");
                String apellido = rs.getString("APELLIDO");

                if (nombre != null) {
                    mesa.setNombreEmpleado(nombre + " " + apellido);
                } else {
                    mesa.setNombreEmpleado("Sin asignar");
                }

                lista.add(mesa);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar mesas: " + e.getMessage());
        }

        return lista;
    }

    // AGREGAR MESA
    public boolean agregarMesa(Mesa mesa) {

        String sql = "INSERT INTO " + esquema
                + ".MESAS (ID_EMPLEADO) VALUES (?)";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (mesa.getIdEmpleado() > 0) {
                ps.setInt(1, mesa.getIdEmpleado());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al agregar mesa: " + e.getMessage());
            return false;
        }
    }

    // ACTUALIZAR MESA
    public boolean actualizarMesa(Mesa mesa) {

        String sql = "UPDATE " + esquema
                + ".MESAS SET ID_EMPLEADO = ? "
                + "WHERE ID_MESA = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (mesa.getIdEmpleado() > 0) {
                ps.setInt(1, mesa.getIdEmpleado());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setInt(2, mesa.getIdMesa());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar mesa: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR MESA
    public boolean eliminarMesa(int idMesa) {

        String sql = "DELETE FROM " + esquema
                + ".MESAS WHERE ID_MESA = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMesa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar mesa: " + e.getMessage());
            return false;
        }
    }
}