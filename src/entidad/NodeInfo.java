package entidad;

public final class NodeInfo {
    private final NodeEndpoint endpoint;
    private final NodeStatus status;
    private final long responseTimeMillis;

    public NodeInfo(NodeEndpoint endpoint, NodeStatus status, long responseTimeMillis) {
        this.endpoint = endpoint;
        this.status = status;
        this.responseTimeMillis = responseTimeMillis;
    }

    public NodeEndpoint getEndpoint() {
        return endpoint;
    }

    public NodeStatus getStatus() {
        return status;
    }

    public long getResponseTimeMillis() {
        return responseTimeMillis;
    }

    public NodeInfo withStatus(NodeStatus newStatus, long rtt) {
        return new NodeInfo(endpoint, newStatus, rtt);
    }
}
