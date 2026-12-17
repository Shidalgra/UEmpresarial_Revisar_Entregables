package modelos;

public class Mesa {

    private int idMesa;
    private int idEmpleado;
    private String nombreEmpleado;

    public Mesa() {
    }

    public Mesa(int idMesa, int idEmpleado, String nombreEmpleado) {
        this.idMesa = idMesa;
        this.idEmpleado = idEmpleado;
        this.nombreEmpleado = nombreEmpleado;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    @Override
    public String toString() {
        return nombreEmpleado;
    }
}