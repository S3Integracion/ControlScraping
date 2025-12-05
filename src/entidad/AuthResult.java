package entidad;

public final class AuthResult {
    private final boolean success;
    private final String message;
    private final Credential credential;

    private AuthResult(boolean success, String message, Credential credential) {
        this.success = success;
        this.message = message;
        this.credential = credential;
    }

    public static AuthResult success(Credential credential) {
        return new AuthResult(true, "", credential);
    }

    public static AuthResult failure(String message) {
        return new AuthResult(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Credential getCredential() {
        return credential;
    }
}
