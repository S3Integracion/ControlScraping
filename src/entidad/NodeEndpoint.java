package entidad;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

public final class NodeEndpoint {
    private final String alias;
    private final String ip;
    private final int port;

    public NodeEndpoint(String alias, String ip, int port) {
        this.alias = validateAlias(alias);
        this.ip = validateIp(ip);
        this.port = validatePort(port);
    }

    public String getAlias() {
        return alias;
    }

    public String getIp() {
        return ip;
    }

    public int getPort() {
        return port;
    }

    private static String validateAlias(String alias) {
        String value = Objects.requireNonNull(alias, "alias").trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("El alias no puede estar vacio");
        }
        return value;
    }

    private static String validateIp(String ip) {
        String value = Objects.requireNonNull(ip, "ip").trim();
        try {
            InetAddress.getByName(value);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("IP invalida: " + ip, e);
        }
        return value;
    }

    private static int validatePort(int port) {
        if (port <= 0 || port > 65535) {
            throw new IllegalArgumentException("Puerto fuera de rango: " + port);
        }
        return port;
    }
}
