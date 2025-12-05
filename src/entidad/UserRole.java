package entidad;

public enum UserRole {
    ADMIN,
    USER;

    public static UserRole fromString(String raw) {
        if (raw == null) {
            return USER;
        }
        for (UserRole value : values()) {
            if (value.name().equalsIgnoreCase(raw.trim())) {
                return value;
            }
        }
        return USER;
    }
}
