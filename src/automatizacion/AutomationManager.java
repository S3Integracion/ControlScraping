package automatizacion;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.swing.SwingUtilities;

import entidad.NodeInfo;
import network.RemoteNodeClient;

public class AutomationManager {

    public interface Listener {
        void onMessage(String message);
    }

    private final ExecutorService executor;
    private final RemoteNodeClient client = new RemoteNodeClient();

    public AutomationManager() {
        this.executor = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors()));
    }

    public void runActions(List<NodeInfo> nodes, String url, List<AutomationAction> actions, Listener listener) {
        if (nodes == null || nodes.isEmpty()) {
            notify(listener, "No hay MINIPC seleccionados para automatizar\n");
            return;
        }
        if (actions == null || actions.isEmpty()) {
            notify(listener, "No se seleccionaron acciones para ejecutar\n");
            return;
        }
        for (NodeInfo info : nodes) {
            executor.submit(() -> runRemote(info, url, actions, listener));
        }
    }

    private void runRemote(NodeInfo nodeInfo, String url, List<AutomationAction> actions, Listener listener) {
        String alias = nodeInfo.getEndpoint().getAlias();
        notify(listener, "[" + alias + "] Iniciando flujo remoto (" + actions.size() + " acciones)\n");
        try {
            String response = client.execute(nodeInfo, actions, url);
            notify(listener, "[" + alias + "] OK\n" + response + "\n");
        } catch (IOException e) {
            notify(listener, "[" + alias + "] Error: " + e.getMessage() + "\n");
        }
    }

    private void notify(Listener listener, String message) {
        if (listener == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> listener.onMessage(message));
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
