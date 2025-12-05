package automatizacion;

import entidad.NodeInfo;

public class OpenConsoleAction implements AutomationAction {

    @Override
    public String code() {
        return "openConsole";
    }

    @Override
    public String name() {
        return "Abrir consola Web Scraper";
    }

    @Override
    public void execute(AutomationRuntime runtime, NodeInfo node) throws AutomationException {
        // TODO: Implementar apertura de consola en Web Scraper.
        runtime.log("[" + node.getEndpoint().getAlias() + "] Abriendo consola (pendiente de implementar)");
    }
}
