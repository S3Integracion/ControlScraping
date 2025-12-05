package interfaz;

import javax.swing.SwingUtilities;

import control.AuthService;

public class Controlador {

    private final AuthService authService;

    public Controlador(AuthService authService) {
        this.authService = authService;
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            Login login = new Login(authService);
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}
