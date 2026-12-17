package controladores;

import conexion.OracleConexion;
import modelos.Plato;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlatosDAO {
    private final String esquema;

    public PlatosDAO(String esquema) {
        this.esquema = esquema.toUpperCase();
    }

    public List<Plato> listarPlatos() {
        List<Plato> lista = new ArrayList<>();
        String sql = "SELECT ID_PLATO, NOMBRE, PRECIO FROM " + esquema + ".PLATOS ORDER BY ID_PLATO";
        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Plato(rs.getInt("ID_PLATO"), rs.getString("NOMBRE"),
                        rs.getDouble("PRECIO")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar platos:");
            e.printStackTrace();
        }
        return lista;
    }

    public boolean agregarPlato(Plato plato) {
        String sql = "INSERT INTO " + esquema + ".PLATOS (NOMBRE, PRECIO) VALUES (?, ?)";
        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, plato.getNombre());
            ps.setDouble(2, plato.getPrecio());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al agregar plato:");
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizarPlato(Plato plato) {
        String sql = "UPDATE " + esquema + ".PLATOS SET NOMBRE = ?, PRECIO = ? WHERE ID_PLATO = ?";
        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, plato.getNombre());
            ps.setDouble(2, plato.getPrecio());
            ps.setInt(3, plato.getIdPlato());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar plato:");
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarPlato(int idPlato) {
        String sql = "DELETE FROM " + esquema + ".PLATOS WHERE ID_PLATO = ?";
        try (Connection con = OracleConexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPlato);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar plato. Puede estar asociado a un detalle de pedido:");
            e.printStackTrace();
            return false;
        }
    }
}
