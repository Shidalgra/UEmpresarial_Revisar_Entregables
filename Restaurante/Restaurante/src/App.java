import javax.swing.SwingUtilities;
import vistas.JFrameLogin;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrameLogin login = new JFrameLogin();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}
