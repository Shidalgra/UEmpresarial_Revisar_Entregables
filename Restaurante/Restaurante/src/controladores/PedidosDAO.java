
package controladores;

import conexion.OracleConexion;
import modelos.Pedido;
import modelos.DetallePedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidosDAO {

    private final String esquema;

    public PedidosDAO(String esquema) {
        this.esquema = esquema.toUpperCase();
    }

    public List<Pedido> listarPedidos() {

        List<Pedido> lista = new ArrayList<>();

        String sql = "SELECT ID_PEDIDO, ID_MESA, FECHA, ESTADO "
                + "FROM " + esquema + ".PEDIDOS ORDER BY ID_PEDIDO";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Pedido(
                        rs.getInt("ID_PEDIDO"),
                        rs.getInt("ID_MESA"),
                        rs.getTimestamp("FECHA"),
                        rs.getString("ESTADO")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar pedidos:");
            e.printStackTrace();
        }

        return lista;
    }

    public boolean agregarPedido(Pedido pedido) {

        String sql = "INSERT INTO " + esquema
                + ".PEDIDOS (ID_MESA, ESTADO) VALUES (?, ?)";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pedido.getIdMesa());
            ps.setString(2, pedido.getEstado());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al agregar pedido:");
            e.printStackTrace();
            return false;
        }
    }

    // Guarda el pedido y todos sus detalles en una sola transacción.
    public boolean guardarPedidoCompleto(
            Pedido pedido, List<DetallePedido> detalles) {

        if (detalles == null || detalles.isEmpty()) {
            System.out.println("El pedido debe tener al menos un plato.");
            return false;
        }

        String sqlPedido = "INSERT INTO " + esquema
                + ".PEDIDOS (ID_MESA, ESTADO) VALUES (?, ?)";

        String sqlDetalle = "INSERT INTO " + esquema
                + ".DETALLE_PEDIDO "
                + "(ID_PEDIDO, ID_PLATO, CANTIDAD, PRECIO_UNITARIO) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = OracleConexion.conectar()) {

            con.setAutoCommit(false);

            try {
                int idPedido;

                // Crear el encabezado y obtener el ID de Oracle.
                try (PreparedStatement ps = con.prepareStatement(
                        sqlPedido, new String[]{"ID_PEDIDO"})) {

                    ps.setInt(1, pedido.getIdMesa());
                    ps.setString(2, pedido.getEstado());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el ID generado."
                            );
                        }

                        idPedido = rs.getInt(1);
                    }
                }

                // Guardar todos los platos con el mismo ID de pedido.
                try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {

                    for (DetallePedido d : detalles) {

                        ps.setInt(1, idPedido);
                        ps.setInt(2, d.getIdPlato());
                        ps.setInt(3, d.getCantidad());
                        ps.setDouble(4, d.getPrecioUnitario());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                pedido.setIdPedido(idPedido);

                return true;

            } catch (SQLException e) {

                con.rollback();

                System.out.println("Error al guardar el pedido completo:");
                e.printStackTrace();

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión:");
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizarPedido(Pedido pedido) {

        String sql = "UPDATE " + esquema
                + ".PEDIDOS SET ID_MESA = ?, ESTADO = ?, "
                + "FECHA = SYSDATE WHERE ID_PEDIDO = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pedido.getIdMesa());
            ps.setString(2, pedido.getEstado());
            ps.setInt(3, pedido.getIdPedido());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar pedido:");
            e.printStackTrace();
            return false;
        }
    }

    // Un pedido que ya tiene platos registrados es una venta y no se puede eliminar.
    public boolean tieneVenta(int idPedido) {

        String sql = "SELECT COUNT(*) FROM " + esquema
                + ".DETALLE_PEDIDO WHERE ID_PEDIDO = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return true; // ante la duda, no permitir el borrado
        }
    }

    public boolean eliminarPedido(int idPedido) {

        if (tieneVenta(idPedido)) {
            return false;
        }

        String sql = "DELETE FROM " + esquema
                + ".PEDIDOS WHERE ID_PEDIDO = ?";

        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar pedido:");
            e.printStackTrace();
            return false;
        }
    }
}
