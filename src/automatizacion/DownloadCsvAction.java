package automatizacion;

import entidad.NodeInfo;

public class DownloadCsvAction implements AutomationAction {

    @Override
    public String code() {
        return "downloadCsv";
    }

    @Override
    public String name() {
        return "Descargar CSV";
    }

    @Override
    public void execute(AutomationRuntime runtime, NodeInfo node) throws AutomationException {
        // TODO: Implementar descarga y transferencia de CSV.
        runtime.log("[" + node.getEndpoint().getAlias() + "] Descargando CSV (pendiente de implementar)");
    }
}
