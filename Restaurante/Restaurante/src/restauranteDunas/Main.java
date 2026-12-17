package restauranteDunas;

import vistas.JFrameLogin;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrameLogin login = new JFrameLogin();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });

    }
}