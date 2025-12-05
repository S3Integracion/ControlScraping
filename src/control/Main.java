package control;

import java.io.IOException;

import interfaz.Controlador;
import server.NodeHttpServer;

public class Main {
	public static void main(String[] args) {
		boolean nodeMode = args != null && args.length > 0 && "node".equalsIgnoreCase(args[0]);
		if (nodeMode) {
			startNode();
			return;
		}
		try {
			AuthService authService = new AuthService();
			Controlador controlador = new Controlador(authService);
			controlador.start();
		} catch (IOException e) {
			System.err.println("No se pudo iniciar la aplicacion: " + e.getMessage());
		}
	}

	private static void startNode() {
		try {
			NodeHttpServer server = new NodeHttpServer(NodeHttpServer.DEFAULT_PORT);
			server.start();
			Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
			// Mantener vivo el hilo principal
			Thread.sleep(Long.MAX_VALUE);
		} catch (Exception e) {
			System.err.println("No se pudo iniciar el modo nodo: " + e.getMessage());
		}
	}
}
