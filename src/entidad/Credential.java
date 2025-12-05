package entidad;

import java.util.Objects;

public final class Credential {
    private final String username;
    private final String passwordHash;
    private final UserRole role;

    public Credential(String username, String passwordHash, UserRole role) {
        this.username = Objects.requireNonNull(username, "username");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.role = Objects.requireNonNull(role, "role");
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }
}
