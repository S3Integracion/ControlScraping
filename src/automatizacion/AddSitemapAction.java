package automatizacion;

import entidad.NodeInfo;

public class AddSitemapAction implements AutomationAction {

    @Override
    public String code() {
        return "addSitemap";
    }

    @Override
    public String name() {
        return "Agregar sitemap";
    }

    @Override
    public void execute(AutomationRuntime runtime, NodeInfo node) throws AutomationException {
        // TODO: Implementar pasos reales para cargar sitemap en Web Scraper.
        runtime.log("[" + node.getEndpoint().getAlias() + "] Cargando sitemap (pendiente de implementar)");
    }
}
