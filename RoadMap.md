# Roadmap de ControlScraping

Plan de entregas incrementales para llegar a una versión utilizable del controlador de scraping distribuido.

## Principios
- Reutilizar el mismo binario en controlador y MINIPC; la configuración define el rol.
- Entidades de acción desacopladas para permitir nuevas operaciones sin modificar la UI.
- Seguridad mínima desde el inicio: autenticación y registro de actividad antes de habilitar acciones remotas.

## Fases
- **Fase 0: Fundamentos del proyecto**
  - Configurar build en Eclipse/Gradle y dependencias de red/IO.
  - Definir `passwd.data` y formato de configuración de nodos (IP, alias, puertos).
  - Establecer logging centralizado y manejo básico de errores.
- **Fase 1: Autenticación y roles**
  - Implementar pantalla de login funcional leyendo `passwd.data`.
  - Rol administrador: alta/baja de usuarios y reseteo de credenciales.
  - Sesiones con tiempo de expiración y bloqueo tras intentos fallidos.
- **Fase 2: Gestión de MINIPC y conectividad**
  - Modelo de nodo con estado (online/offline/ocupado).
  - Ping de salud y tiempo de respuesta por IP.
  - Vista con checkboxes para seleccionar nodos disponibles.
- **Fase 3: Motor de acciones con Web Scraper**
  - Entidad de acción base con cola y reintentos.
  - Acciones mínimas: agregar sitemap, ejecutar sitemap, abrir consola, descargar CSV.
  - Retroalimentación de estado por nodo (pendiente, en progreso, completado, error).
- **Fase 4: Programación y orquestación**
  - Temporizador/cronómetro para ejecuciones diferidas.
  - Ejecución paralela en nodos seleccionados con límites de concurrencia configurables.
  - Cancelación segura de tareas en curso.
- **Fase 5: Transferencia de archivos y consolidación**
  - Canal para enviar/recibir archivos y directorios con control de permisos.
  - Descarga centralizada de CSV y empaquetado por lote/acción.
  - Limpieza automática de temporales y verificación de integridad.
- **Fase 6: Observabilidad y hardening**
  - Logs por nodo y auditoría de acciones por usuario.
  - Alertas básicas (por ejemplo, notificación al terminar un lote o al fallar un nodo).
  - Validaciones de entrada para rutas, nombres de sitemap y parámetros de Web Scraper.
- **Fase 7: UX y entrega**
  - Refinar la UI de WindowBuilder (flujo principal, estados y mensajes).
  - Documentar instalación/operación y empaquetar binarios para Windows 11 25H2.
  - Pruebas de humo en laboratorio con al menos 3 MINIPC antes de escalar a 30.

## Hitos de éxito
- Primer login funcional con control de roles.
- Ejecución remota de un sitemap en al menos 3 MINIPC y descarga de CSV centralizada.
- Ejecuciones programadas operativas sin intervención manual durante un turno completo.
