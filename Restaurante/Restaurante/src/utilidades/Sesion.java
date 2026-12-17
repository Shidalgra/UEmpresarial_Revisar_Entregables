package utilidades;

public class Sesion {
    public static String usuarioActual;
    public static String puestoActual;

    public static void setUsuarioActual(String usuario) {
        usuarioActual = usuario;
    }

    public static String getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean esUsuarioPrincipal() {
        return "SHIDALGRA".equalsIgnoreCase(usuarioActual);
    }

    public static boolean puedeAcceder(String modulo) {
        String p = puestoActual == null ? "" : puestoActual.trim().toLowerCase();
        if (p.equals("gerente"))
            return true;
        if (p.equals("cajero"))
            return !modulo.equals("EMPLEADOS");
        if (p.equals("mesero"))
            return modulo.equals("MESAS") || modulo.equals("PEDIDOS") || modulo.equals("PLATOS");
        return false;
    }

    public static boolean puedeEditar(String modulo) {
        String p = puestoActual == null ? "" : puestoActual.trim().toLowerCase();
        if (p.equals("gerente"))
            return true;
        if (p.equals("cajero"))
            return !modulo.equals("EMPLEADOS");
        return false;
    }
}
