
package controladores;

import conexion.OracleConexion;
import modelos.DetallePedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetallePedidoDAO {

    private final String esquema;

    public DetallePedidoDAO(String esquema) {
        this.esquema = esquema.toUpperCase();
    }

    public List<DetallePedido> listarDetalles(int idPedido) {

        List<DetallePedido> lista = new ArrayList<>();

        String sql = "SELECT d.ID_PEDIDO, d.ID_PLATO, p.NOMBRE, "
                + "d.CANTIDAD, d.PRECIO_UNITARIO "
                + "FROM " + esquema + ".DETALLE_PEDIDO d "
                + "JOIN " + esquema + ".PLATOS p "
                + "ON p.ID_PLATO = d.ID_PLATO "
                + "WHERE d.ID_PEDIDO = ? ORDER BY p.NOMBRE";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    DetallePedido d = new DetallePedido(
                            rs.getInt("ID_PEDIDO"),
                            rs.getInt("ID_PLATO"),
                            rs.getInt("CANTIDAD"),
                            rs.getDouble("PRECIO_UNITARIO")
                    );

                    d.setNombrePlato(rs.getString("NOMBRE"));

                    lista.add(d);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar detalles:");
            e.printStackTrace();
        }

        return lista;
    }

    // Registra un plato en el pedido usando el procedimiento almacenado SP_AGREGAR_DETALLE_PEDIDO.
    // Devuelve "OK" si se guardó, o el mensaje de error que regresó el procedimiento.
    public String agregarDetalle(DetallePedido d) {

        String sql = "{call " + esquema
                + ".SP_AGREGAR_DETALLE_PEDIDO(?, ?, ?, ?, ?)}";

        try (Connection con = OracleConexion.conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, d.getIdPedido());
            cs.setInt(2, d.getIdPlato());
            cs.setInt(3, d.getCantidad());
            cs.setDouble(4, d.getPrecioUnitario());
            cs.registerOutParameter(5, Types.VARCHAR);

            cs.execute();

            return cs.getString(5);

        } catch (SQLException e) {
            System.out.println("Error al llamar SP_AGREGAR_DETALLE_PEDIDO:");
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

}
