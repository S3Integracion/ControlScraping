package control;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import entidad.NodeEndpoint;
import entidad.NodeInfo;
import entidad.NodeStatus;

public class NodeRegistry {
    private static final String DEFAULT_PATH = "nodes.data";

    private final File storageFile;
    private List<NodeInfo> nodes;

    public NodeRegistry() throws IOException {
        this(DEFAULT_PATH);
    }

    public NodeRegistry(String path) throws IOException {
        this.storageFile = new File(path);
        this.nodes = load();
    }

    public List<NodeInfo> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    public synchronized void addNode(NodeEndpoint endpoint) throws IOException {
        if (existsAlias(endpoint.getAlias())) {
            throw new IOException("El alias ya existe: " + endpoint.getAlias());
        }
        List<NodeInfo> updated = new ArrayList<>(nodes);
        updated.add(new NodeInfo(endpoint, NodeStatus.UNKNOWN, -1));
        save(updated);
    }

    public synchronized void removeByAliases(List<String> aliases) throws IOException {
        if (aliases == null || aliases.isEmpty()) {
            return;
        }
        List<NodeInfo> updated = new ArrayList<>();
        for (NodeInfo info : nodes) {
            if (!aliases.contains(info.getEndpoint().getAlias())) {
                updated.add(info);
            }
        }
        save(updated);
    }

    public void replaceAll(List<NodeInfo> refreshed) {
        this.nodes = new ArrayList<>(refreshed);
    }

    public boolean existsAlias(String alias) {
        return nodes.stream().anyMatch(n -> n.getEndpoint().getAlias().equalsIgnoreCase(alias));
    }

    private List<NodeInfo> load() throws IOException {
        if (!storageFile.exists()) {
            return new ArrayList<>();
        }
        List<NodeInfo> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(storageFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split(":");
                if (parts.length < 3) {
                    continue;
                }
                String alias = parts[0].trim();
                String ip = parts[1].trim();
                int port = Integer.parseInt(parts[2].trim());
                list.add(new NodeInfo(new NodeEndpoint(alias, ip, port), NodeStatus.UNKNOWN, -1));
            }
        }
        return list;
    }

    private void save(List<NodeInfo> updated) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(storageFile, StandardCharsets.UTF_8))) {
            for (NodeInfo info : updated) {
                NodeEndpoint endpoint = info.getEndpoint();
                writer.write(String.format("%s:%s:%d%n", endpoint.getAlias(), endpoint.getIp(), endpoint.getPort()));
            }
        }
        this.nodes = updated.stream().collect(Collectors.toList());
    }
}
