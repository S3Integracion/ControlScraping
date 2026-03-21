# Requerimientos de ControlScraping (.NET 8)

Aplicacion para orquestar tareas remotas (procesos y scraping) en ~30 PC Windows desde una estacion central, usando un agente Windows Service y un controlador web.

## Alcance y actores
- **Operadores**: lanzan acciones sobre nodos, ven estado y descargan CSV.
- **Administradores**: gestionan nodos, claves, plantillas de accion y programacion.
- **Nodos (agentes)**: PC Windows con servicio ControlScraping.Agent.
- **Controlador web**: UI y API central (ControlScraping.Web).

## Requerimientos funcionales
- **Autenticacion y roles**
  - Login en el controlador (al menos roles operador/administrador).
  - Clave por nodo (api key) para llamadas del controlador al agente.
- **Gestion de nodos**
  - Registro de alias, IP, puerto, api key y estado (online/offline/busy, RTT).
  - Ping periodico y reintentos configurables.
- **Acciones remotas**
  - Acciones base: `RunProcess` (ejecutable + args) y variantes declaradas (`AddSitemap`, `RunSitemap`, `OpenConsole`, `DownloadCsv`) que invocan programas/scripts nativos en el nodo.
  - Ejecucion paralela sobre nodos seleccionados, con limite de concurrencia.
  - Estados por accion: pending, running, success, fail, timeout; captura de stdout/stderr.
- **Programacion**
  - Lanzamiento inmediato y diferido (temporizador/cron).
  - Cancelacion de acciones pendientes.
- **Transferencia de archivos**
  - Descarga de archivos generados por el agente (`/download`).
  - Carpeta de almacenamiento central configurable.
- **Observabilidad**
  - Bitacora por nodo/accion con timestamps.
  - Logs en agente y controlador (nivel configurable).
- **Seguridad**
  - API key obligatoria en cada request al agente.
  - Lista blanca de acciones/ejecutables permitidos en el agente.
  - Opcional mTLS interno.
- **Interfaz de usuario**
  - Panel web: lista de nodos, seleccion de acciones, programacion, progreso y descargas.

## Requerimientos no funcionales
- **Plataforma**: Windows 11; .NET 8 en nodos y controlador.
- **Rendimiento**: soportar 30 nodos en ejecucion concurrente; tiempo de ping < 5 s para el conjunto.
- **Resiliencia**: reintentos en llamadas a nodos; timeouts configurables; no bloquear todo el lote por un nodo caido.
- **Seguridad**: claves almacenadas de forma segura en el controlador; trafico cifrado opcional; validacion de entradas.
- **Usabilidad**: UI en espanol, flujos cortos (<3 pasos para una ejecucion tipica).
- **Mantenibilidad**: modular (Shared, Agent, Web), configuracion via appsettings/env vars, logs y documentacion actualizados.

## Supuestos y dependencias
- Los nodos pueden ejecutar procesos/scripts sin necesidad de Playwright/Selenium (no requerido en este alcance).
- Conectividad IP estable; firewall permite el puerto configurado del agente.
- Las rutas de descarga en nodos y en el controlador son accesibles para el usuario del servicio.

## Criterios de aceptacion iniciales
- Controlador lista nodos, muestra estado online/offline y RTT.
- Puede lanzar `RunProcess` simple en 3 nodos y recuperar stdout/stderr.
- Puede ejecutar `RunSitemap` y descargar un CSV centralizado.
