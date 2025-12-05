package automatizacion;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Provee dependencias comunes para las acciones (browser automation, URL de trabajo y logger).
 */
public class AutomationRuntime {
    private final BrowserAutomation automation;
    private final String url;
    private final Consumer<String> logger;

    public AutomationRuntime(String url, Consumer<String> logger, String logFileName) throws AutomationException {
        this.url = Objects.requireNonNull(url, "url");
        this.logger = Objects.requireNonNull(logger, "logger");
        Path logPath = Paths.get(System.getProperty("user.home"), logFileName);
        this.automation = new BrowserAutomation(logPath);
    }

    public BrowserAutomation browser() {
        return automation;
    }

    public String url() {
        return url;
    }

    public void log(String message) {
        logger.accept(message);
    }
}
