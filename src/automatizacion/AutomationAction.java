package automatizacion;

import entidad.NodeInfo;

/**
 * Representa una accion automatizada que puede ejecutarse sobre un nodo.
 * Cada implementacion debe completar el cuerpo de execute().
 */
public interface AutomationAction {
    /**
     * Identificador corto para envio remoto (sin espacios).
     */
    String code();

    /**
     * Nombre legible para UI o logs.
     */
    String name();

    void execute(AutomationRuntime runtime, NodeInfo node) throws AutomationException;
}
