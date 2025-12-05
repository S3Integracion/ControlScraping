package control;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import entidad.NodeEndpoint;
import entidad.NodeInfo;
import entidad.NodeStatus;

public class HealthCheckService {
    private static final Duration TIMEOUT = Duration.ofSeconds(3);
    private final NodeRegistry registry;

    public HealthCheckService(NodeRegistry registry) {
        this.registry = registry;
    }

    public List<NodeInfo> refreshStatus() {
        List<NodeInfo> results = new ArrayList<>();
        for (NodeInfo info : registry.getNodes()) {
            NodeInfo refreshed = checkNode(info);
            results.add(refreshed);
        }
        registry.replaceAll(results);
        return results;
    }

    private NodeInfo checkNode(NodeInfo info) {
        NodeEndpoint endpoint = info.getEndpoint();
        Instant start = Instant.now();
        try {
            ping(endpoint);
            long rtt = Duration.between(start, Instant.now()).toMillis();
            return info.withStatus(NodeStatus.ONLINE, rtt);
        } catch (IOException ex) {
            return info.withStatus(NodeStatus.OFFLINE, -1);
        }
    }

    private void ping(NodeEndpoint endpoint) throws IOException {
        InetAddress address = InetAddress.getByName(endpoint.getIp());
        if (!address.isReachable((int) TIMEOUT.toMillis())) {
            throw new IOException("Nodo no alcanzable: " + endpoint.getIp());
        }
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(endpoint.getIp(), endpoint.getPort()), (int) TIMEOUT.toMillis());
        }
    }
}
