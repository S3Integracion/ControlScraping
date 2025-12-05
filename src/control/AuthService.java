package control;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import entidad.AuthResult;
import entidad.Credential;
import entidad.SessionInfo;
import entidad.UserRole;

public class AuthService {
    private static final String DEFAULT_PASSWD_PATH = "passwd.data";
    private static final int MAX_ATTEMPTS = 3;
    private static final Duration SESSION_TTL = Duration.ofMinutes(30);

    private final Map<String, Credential> credentialsByUser;
    private final Map<String, Integer> failedAttempts;
    private SessionInfo currentSession;

    public AuthService() throws IOException {
        this(DEFAULT_PASSWD_PATH);
    }

    public AuthService(String passwdPath) throws IOException {
        this.credentialsByUser = Collections.unmodifiableMap(loadCredentials(passwdPath));
        this.failedAttempts = new HashMap<>();
    }

    public AuthResult authenticate(String username, String password) {
        if (username == null || password == null) {
            return AuthResult.failure("Usuario y contrasena requeridos");
        }
        String normalizedUser = username.trim().toLowerCase();
        Credential credential = credentialsByUser.get(normalizedUser);
        if (credential == null) {
            return AuthResult.failure("Usuario no encontrado");
        }
        if (isLocked(normalizedUser)) {
            return AuthResult.failure("Cuenta bloqueada temporalmente por intentos fallidos");
        }
        String candidateHash = hash(password);
        if (!credential.getPasswordHash().equals(candidateHash)) {
            registerFailedAttempt(normalizedUser);
            return AuthResult.failure("Credenciales incorrectas");
        }
        resetAttempts(normalizedUser);
        currentSession = new SessionInfo(credential, Instant.now(), SESSION_TTL.getSeconds());
        return AuthResult.success(credential);
    }

    public Optional<SessionInfo> getActiveSession() {
        if (currentSession == null) {
            return Optional.empty();
        }
        if (currentSession.isExpired(Instant.now())) {
            currentSession = null;
            return Optional.empty();
        }
        return Optional.of(currentSession);
    }

    public void logout() {
        currentSession = null;
    }

    private static Map<String, Credential> loadCredentials(String path) throws IOException {
        Map<String, Credential> map = new HashMap<>();
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("No se encontro " + path + ". Crea el archivo con usuarios y roles (usuario:hash:rol).");
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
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
                String username = parts[0].trim().toLowerCase();
                String hash = parts[1].trim();
                UserRole role = UserRole.fromString(parts[2]);
                map.put(username, new Credential(username, hash, role));
            }
        }
        return map;
    }

    private boolean isLocked(String username) {
        return failedAttempts.getOrDefault(username, 0) >= MAX_ATTEMPTS;
    }

    private void registerFailedAttempt(String username) {
        failedAttempts.merge(username, 1, Integer::sum);
    }

    private void resetAttempts(String username) {
        failedAttempts.remove(username);
    }

    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : result) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se encontro SHA-256", e);
        }
    }
}
