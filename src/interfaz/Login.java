package interfaz;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import control.AuthService;
import entidad.AuthResult;
import entidad.SessionInfo;

public class Login extends JFrame {
	private static final long serialVersionUID = 1L;

	private final AuthService authService;
	private JTextField usernameField;
	private JPasswordField passwordField;
	private JLabel statusLabel;

	public Login(AuthService authService) {
		this.authService = authService;
		buildUi();
	}

	private void buildUi() {
		setTitle("ControlScraping - Inicio de sesion");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(480, 280);

		var background = UiTheme.gradientPanel();
		background.setLayout(new GridBagLayout());
		background.setBorder(new EmptyBorder(16, 16, 16, 16));
		setContentPane(background);

		var card = new JPanel(new GridBagLayout());
		card.setOpaque(true);
		card.setBackground(UiTheme.CARD);
		card.setBorder(UiTheme.cardBorder());
		background.add(card);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 6, 6, 6);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		JLabel title = new JLabel("ControlScraping");
		title.setForeground(UiTheme.TEXT);
		title.setFont(title.getFont().deriveFont(18f));
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		card.add(title, gbc);

		JLabel subtitle = new JLabel("Administra tus nodos con credenciales seguras");
		UiTheme.setMuted(subtitle);
		gbc.gridy++;
		card.add(subtitle, gbc);

		gbc.gridwidth = 1;
		gbc.gridy++;
		JLabel userLabel = new JLabel("Usuario");
		userLabel.setForeground(UiTheme.TEXT);
		card.add(userLabel, gbc);

		usernameField = new JTextField();
		UiTheme.styleField(usernameField);
		gbc.gridx = 1;
		card.add(usernameField, gbc);

		gbc.gridx = 0;
		gbc.gridy++;
		JLabel passLabel = new JLabel("Contrasena");
		passLabel.setForeground(UiTheme.TEXT);
		card.add(passLabel, gbc);

		passwordField = new JPasswordField();
		UiTheme.styleField(passwordField);
		gbc.gridx = 1;
		card.add(passwordField, gbc);

		gbc.gridx = 0;
		gbc.gridy++;
		JButton loginButton = new JButton("Ingresar");
		loginButton.addActionListener(e -> attemptLogin());
		getRootPane().setDefaultButton(loginButton);
		UiTheme.styleButton(loginButton);
		card.add(loginButton, gbc);

		JButton exitButton = new JButton("Salir");
		exitButton.addActionListener(e -> dispose());
		UiTheme.styleSecondaryButton(exitButton);
		gbc.gridx = 1;
		card.add(exitButton, gbc);

		statusLabel = new JLabel(" ");
		statusLabel.setForeground(UiTheme.DANGER);
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.gridwidth = 2;
		card.add(statusLabel, gbc);
	}

	private void attemptLogin() {
		String username = usernameField.getText();
		String password = new String(passwordField.getPassword());
		AuthResult result = authService.authenticate(username, password);
		if (!result.isSuccess()) {
			statusLabel.setText(result.getMessage());
			return;
		}
		SessionInfo sessionInfo = authService.getActiveSession().orElse(null);
		if (sessionInfo == null) {
			statusLabel.setText("La sesion expiro, intente de nuevo");
			return;
		}
		openPrincipal(sessionInfo);
	}

	private void openPrincipal(SessionInfo sessionInfo) {
		SwingUtilities.invokeLater(() -> {
			Principal principal = new Principal(sessionInfo, authService);
			principal.setLocationRelativeTo(this);
			principal.setVisible(true);
			dispose();
		});
	}
}
