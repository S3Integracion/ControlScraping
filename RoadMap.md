# Roadmap de ControlScraping

Plan de entregas incrementales para llegar a una version utilizable del controlador de scraping distribuido.

## Principios
- Reutilizar el mismo binario en controlador y MINIPC; la configuracion define el rol.
- Entidades de accion desacopladas para permitir nuevas operaciones sin modificar la UI.
- Seguridad minima desde el inicio: autenticacion y registro de actividad antes de habilitar acciones remotas.

## Fases
- **Fase 0: Fundamentos del proyecto**
  - Configurar build en Eclipse/Gradle y dependencias de red/IO.
  - Definir `passwd.data` y formato de configuracion de nodos (IP, alias, puertos).
  - Establecer logging centralizado y manejo basico de errores.
- **Fase 1: Autenticacion y roles**
  - Pantalla de login funcional leyendo `passwd.data`.
  - Rol administrador: alta/baja de usuarios y reseteo de credenciales.
  - Sesiones con tiempo de expiracion y bloqueo tras intentos fallidos.
- **Fase 2: Gestion de MINIPC y conectividad**
  - Modelo de nodo con estado (online/offline/ocupado).
  - Ping de salud y tiempo de respuesta por IP.
  - Vista con tabla y casillas para seleccionar nodos disponibles.
- **Fase 3: Motor de acciones con Web Scraper**
  - Entidad de accion base con cola y reintentos.
  - Acciones minimas: agregar sitemap, ejecutar sitemap, abrir consola, descargar CSV.
  - Retroalimentacion de estado por nodo (pendiente, en progreso, completado, error).
- **Fase 4: Programacion y orquestacion**
  - Temporizador/cronometro para ejecuciones diferidas.
  - Ejecucion paralela en nodos seleccionados con limites de concurrencia configurables.
  - Cancelacion segura de tareas en curso.
- **Fase 5: Transferencia de archivos y consolidacion**
  - Canal para enviar/recibir archivos y directorios con control de permisos.
  - Descarga centralizada de CSV y empaquetado por lote/accion.
  - Limpieza automatica de temporales y verificacion de integridad.
- **Fase 6: Observabilidad y hardening**
  - Logs por nodo y auditoria de acciones por usuario.
  - Alertas basicas (por ejemplo, notificacion al terminar un lote o al fallar un nodo).
  - Validaciones de entrada para rutas, nombres de sitemap y parametros de Web Scraper.
- **Fase 7: UX y entrega**
  - Refinar la UI (flujo principal, estados y mensajes).
  - Documentar instalacion/operacion y empaquetar binarios para Windows 11 25H2.
  - Pruebas de humo en laboratorio con al menos 3 MINIPC antes de escalar a 30.

## Hitos de exito
- Primer login funcional con control de roles.
- Ejecucion remota/simulada de un sitemap en al menos 3 MINIPC y descarga de CSV centralizada.
- Ejecuciones programadas operativas sin intervencion manual durante un turno completo.
