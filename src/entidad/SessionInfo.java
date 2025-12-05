package entidad;

import java.time.Instant;

public final class SessionInfo {
    private final Credential credential;
    private final Instant createdAt;
    private final long ttlSeconds;

    public SessionInfo(Credential credential, Instant createdAt, long ttlSeconds) {
        this.credential = credential;
        this.createdAt = createdAt;
        this.ttlSeconds = ttlSeconds;
    }

    public Credential getCredential() {
        return credential;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isExpired(Instant now) {
        return createdAt.plusSeconds(ttlSeconds).isBefore(now);
    }
}
