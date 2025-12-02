# Requerimientos de ControlScraping

Documento de alcance y especificaciones para la aplicación que orquesta tareas de scraping en ~30 MINIPC con la extensión Web Scraper de Chrome.

## Alcance y actores
- **Usuarios**: operadores que ejecutan procesos; pueden ver nodos y lanzar acciones.
- **Administradores**: además de lo anterior, administran credenciales y configuración global.
- **Nodos MINIPC**: computadoras Windows 11 25H2 con Chrome y la extensión Web Scraper instalada.
- **Estación central**: instancia desde la cual se coordinan las ejecuciones; ejecuta el mismo binario que los nodos.

## Requerimientos funcionales
- **Autenticación y roles**
  - Pantalla de login previa a cualquier acción.
  - Credenciales almacenadas en `passwd.data`; sólo administradores pueden crear/editar usuarios y administradores.
  - Sesiones con cierre seguro y bloqueo tras intentos fallidos configurables.
- **Gestión de MINIPC**
  - Registro de nodos por IP, alias y puerto (si aplica).
  - Visualización del estado de conexión (online, offline, ocupado) y tiempo de respuesta.
  - Selección de nodos mediante checkboxes para cada ejecución.
- **Acciones sobre Web Scraper**
  - Entidades de acción reutilizables: agregar sitemap, ejecutar sitemap, abrir consola de Web Scraper en una vista dada, descargar CSV resultantes.
  - Ejecución en paralelo en todas o algunas MINIPC seleccionadas, con límites de concurrencia configurables.
  - Retroalimentación de progreso por nodo (pendiente, en progreso, completado, error) y resumen al finalizar.
- **Programación y temporizador**
  - Ejecución inmediata o diferida mediante temporizador/cronómetro.
  - Cancelación o reprogramación de tareas antes de su disparo.
  - Persistencia opcional de plantillas de tareas frecuentes.
- **Transferencia de archivos**
  - Envío y recepción de archivos/directorios entre la estación central y las MINIPC seleccionadas.
  - Descarga centralizada de CSV generados por las ejecuciones, con ubicación de destino configurable.
  - Limpieza de temporales y verificación de integridad de archivos transferidos.
- **Permisos y seguridad de SO**
  - Solicitud explícita de permisos para manipular archivos/directorios cuando el sistema lo requiera.
  - Validación de rutas y nombres de archivos antes de cualquier operación remota.
- **Interfaz de usuario**
  - Construida con WindowBuilder (Java Swing), orientada a operadores no técnicos.
  - Vistas mínimas: login, panel principal con lista de MINIPC, selección de acciones, configuración de temporizador, panel de resultados/descargas.
- **Gestión de errores y registro**
  - Log por nodo y por acción con marca de tiempo y usuario.
  - Manejo de timeouts, reintentos y reporte de causas comunes (conexión, permisos, fallos de Web Scraper).

## Requerimientos no funcionales
- **Plataforma**: Windows 11 25H2 en todas las máquinas; JDK 17 o superior.
- **Rendimiento**: soportar al menos 30 MINIPC en ejecución concurrente; respuesta de estado de nodos < 5 s en la vista principal.
- **Disponibilidad y resiliencia**: reintentos configurables ante caídas de red; operaciones idempotentes cuando aplique (por ejemplo, cargar un sitemap existente).
- **Seguridad**: almacenamiento local de `passwd.data` sin texto plano accesible para usuarios sin privilegios; auditoría básica de acciones por usuario.
- **Usabilidad**: UI en español, mensajes claros y consistentes, flujos cortos (máximo 3 pasos para lanzar una ejecución estándar).
- **Mantenibilidad**: código modular (interfaz, control, acciones), logs configurables y documentación actualizada (`README.md`, `RoadMap.md`).

## Supuestos y dependencias
- Todas las MINIPC tienen Chrome y la extensión Web Scraper instalada y configurada para descargas automáticas.
- Conectividad IP estable entre la estación central y cada MINIPC; firewalls permiten el puerto usado por la aplicación.
- Las credenciales iniciales y `passwd.data` son provistos por el equipo de desarrollo/operaciones.
- No se usará control remoto de pantalla; toda interacción con Web Scraper se hace vía acciones automatizadas.

## Criterios de aceptación iniciales
- Login operativo con diferenciación de roles y bloqueo tras intentos fallidos.
- Visualización del estado de al menos 3 MINIPC y ejecución remota de un sitemap en paralelo.
- Descarga centralizada de los CSV generados y confirmación de integridad.
