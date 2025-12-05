package automatizacion;

import entidad.NodeInfo;

public class RunSitemapAction implements AutomationAction {

    @Override
    public String code() {
        return "runSitemap";
    }

    @Override
    public String name() {
        return "Ejecutar sitemap";
    }

    @Override
    public void execute(AutomationRuntime runtime, NodeInfo node) throws AutomationException {
        // TODO: Implementar ejecucion real del sitemap.
        runtime.log("[" + node.getEndpoint().getAlias() + "] Ejecutando sitemap (pendiente de implementar)");
    }
}
