package automatizacion;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class BrowserAutomation {

    private final Logger logger = Logger.getLogger(BrowserAutomation.class.getName());
    private final Robot robot;

    public BrowserAutomation(Path logPath) throws AutomationException {
        try {
            this.robot = new Robot();
            robot.setAutoDelay(150);
        } catch (AWTException e) {
            throw new AutomationException("No se pudo inicializar Robot", e);
        }
        setupLogger(logPath);
    }

    public void openChrome(String url) throws AutomationException {
        log("Abriendo Chrome con URL: " + url);
        runCommand(new String[] {"cmd", "/c", "start", "",
                "\"C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe\"",
                "--new-window", url});
        sleep(Duration.ofSeconds(5));
        maximizeActiveWindow();
    }

    public void openFirefox(String url) throws AutomationException {
        log("Abriendo Firefox con URL: " + url);
        runCommand(new String[] {"cmd", "/c", "start", "", "firefox", "-new-window", url});
        sleep(Duration.ofSeconds(5));
        maximizeActiveWindow();
    }

    public void maximizeActiveWindow() {
        log("Maximizando ventana activa");
        robot.keyPress(KeyEvent.VK_WINDOWS);
        robot.keyPress(KeyEvent.VK_UP);
        robot.keyRelease(KeyEvent.VK_UP);
        robot.keyRelease(KeyEvent.VK_WINDOWS);
        sleep(Duration.ofSeconds(1));
    }

    public void openDevTools() {
        log("Abriendo DevTools (Ctrl+Shift+I)");
        pressKeys(KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT, KeyEvent.VK_I);
        sleep(Duration.ofSeconds(2));
        log("Backup con F12");
        pressKey(KeyEvent.VK_F12);
        sleep(Duration.ofSeconds(1));
    }

    public void click(int x, int y) {
        log("Click en " + x + "," + y);
        robot.mouseMove(x, y);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        sleep(Duration.ofMillis(500));
    }

    public void type(String text) {
        log("Escribiendo: " + text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new StringSelection(text), null);
        pressKeys(KeyEvent.VK_CONTROL, KeyEvent.VK_V);
        sleep(Duration.ofMillis(400));
    }

    public void pressKey(int keyCode) {
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }

    public void pressKeys(int... keys) {
        for (int key : keys) {
            robot.keyPress(key);
        }
        for (int i = keys.length - 1; i >= 0; i--) {
            robot.keyRelease(keys[i]);
        }
    }

    public void runCommand(String[] command) throws AutomationException {
        try {
            new ProcessBuilder(command).start();
        } catch (IOException e) {
            throw new AutomationException("Error ejecutando comando", e);
        }
    }

    private void setupLogger(Path logPath) throws AutomationException {
        try {
            FileHandler handler = new FileHandler(logPath.toString(), false);
            handler.setFormatter(new SimpleFormatter());
            logger.addHandler(handler);
        } catch (IOException e) {
            throw new AutomationException("No se pudo configurar logging", e);
        }
    }

    private void log(String message) {
        logger.info(message);
    }

    private void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}