package modelos;

import java.sql.Timestamp;

public class Pedido {
    private int idPedido;
    private int idMesa;
    private Timestamp fecha;
    private String estado;

    public Pedido() {}

    public Pedido(int idPedido, int idMesa, Timestamp fecha, String estado) {
        this.idPedido = idPedido;
        this.idMesa = idMesa;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdMesa() { return idMesa; }
    public void setIdMesa(int idMesa) { this.idMesa = idMesa; }
    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
