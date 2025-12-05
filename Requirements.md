# Requerimientos de ControlScraping

Alcance y especificaciones para la aplicacion que orquesta tareas de scraping en ~30 MINIPC usando la extension Web Scraper de Chrome.

## Alcance y actores
- **Usuarios**: operadores que ejecutan procesos; pueden ver nodos y lanzar acciones.
- **Administradores**: ademas de lo anterior, administran credenciales y configuracion global.
- **Nodos MINIPC**: computadoras Windows 11 25H2 con Chrome y Web Scraper instalados.
- **Estacion central**: instancia desde la cual se coordinan las ejecuciones; ejecuta el mismo binario que los nodos.

## Requerimientos funcionales
- **Autenticacion y roles**
  - Pantalla de login previa a cualquier accion.
  - Credenciales en `passwd.data` (usuario:hash:rol); solo administradores pueden crear/editar usuarios y administradores.
  - Sesiones con cierre seguro y bloqueo tras intentos fallidos configurables.
- **Gestion de MINIPC**
  - Registro de nodos por IP, alias y puerto.
  - Visualizacion del estado de conexion (online, offline, ocupado) y tiempo de respuesta.
  - Seleccion de nodos mediante casillas para cada ejecucion.
- **Acciones sobre Web Scraper**
  - Entidades de accion reutilizables: agregar sitemap, ejecutar sitemap, abrir consola de Web Scraper, descargar CSV resultantes.
  - Ejecucion en paralelo en todas o algunas MINIPC seleccionadas, con limites de concurrencia configurables.
  - Retroalimentacion de progreso por nodo (pendiente, en progreso, completado, error) y resumen al finalizar.
- **Programacion y temporizador**
  - Ejecucion inmediata o diferida mediante temporizador/cronometro.
  - Cancelacion o reprogramacion de tareas antes de su disparo.
  - Plantillas de tareas frecuentes como opcion.
- **Transferencia de archivos**
  - Envio y recepcion de archivos/directorios entre la estacion central y las MINIPC seleccionadas.
  - Descarga centralizada de CSV generados por las ejecuciones, con ubicacion de destino configurable.
  - Limpieza de temporales y verificacion de integridad de archivos transferidos.
- **Permisos y seguridad de SO**
  - Solicitud explicita de permisos para manipular archivos/directorios cuando el sistema lo requiera.
  - Validacion de rutas y nombres de archivos antes de cualquier operacion remota.
- **Interfaz de usuario**
  - Construida con WindowBuilder (Java Swing), orientada a operadores no tecnicos.
  - Vistas minimas: login, panel principal con lista de MINIPC, seleccion de acciones, configuracion de temporizador, panel de resultados/descargas.
- **Gestion de errores y registro**
  - Log por nodo y por accion con marca de tiempo y usuario.
  - Manejo de timeouts, reintentos y reporte de causas comunes (conexion, permisos, fallos de Web Scraper).

## Requerimientos no funcionales
- **Plataforma**: Windows 11 25H2 en todas las maquinas; JDK 17 o superior.
- **Rendimiento**: soportar al menos 30 MINIPC en ejecucion concurrente; respuesta de estado de nodos < 5 s en la vista principal.
- **Disponibilidad y resiliencia**: reintentos configurables ante caidas de red; operaciones idempotentes cuando aplique (por ejemplo, cargar un sitemap existente).
- **Seguridad**: almacenamiento local de `passwd.data` sin texto plano accesible para usuarios sin privilegios; auditoria basica de acciones por usuario.
- **Usabilidad**: UI en espanol, mensajes claros y consistentes, flujos cortos (maximo 3 pasos para lanzar una ejecucion estandar).
- **Mantenibilidad**: codigo modular (interfaz, control, acciones), logs configurables y documentacion actualizada (`README.md`, `RoadMap.md`).

## Supuestos y dependencias
- Todas las MINIPC tienen Chrome y la extension Web Scraper instalada y configurada para descargas automaticas.
- Conectividad IP estable entre la estacion central y cada MINIPC; firewalls permiten el puerto usado por la aplicacion.
- Las credenciales iniciales y `passwd.data` son provistos por el equipo de desarrollo/operaciones.
- No se usara control remoto de pantalla; toda interaccion con Web Scraper se hace via acciones automatizadas.

## Criterios de aceptacion iniciales
- Login operativo con diferenciacion de roles y bloqueo tras intentos fallidos.
- Visualizacion del estado de al menos 3 MINIPC y ejecucion remota de un sitemap en paralelo.
- Descarga centralizada de los CSV generados y confirmacion de integridad.
