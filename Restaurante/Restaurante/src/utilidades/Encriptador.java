package utilidades;
 
import com.password4j.Password;
 
public class Encriptador {
 
    public static String encriptar(String passPlana) {
        if (passPlana == null || passPlana.trim().isEmpty()) {
            return null;
        }
        return Password.hash(passPlana).withBcrypt().getResult();
    }
 
    public static boolean verificar(String passPlana, String hashBD) {
        if (passPlana == null || hashBD == null || hashBD.trim().isEmpty()) {
            return false;
        }
        return Password.check(passPlana, hashBD).withBcrypt();
    }
}