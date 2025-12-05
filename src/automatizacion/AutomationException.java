package automatizacion;

public class AutomationException extends Exception {
    private static final long serialVersionUID = 1L;

    public AutomationException(String message) {
        super(message);
    }

    public AutomationException(String message, Throwable cause) {
        super(message, cause);
    }
}
