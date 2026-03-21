# ControlScraping (.NET 8)

Plataforma centralizada para orquestar y controlar de forma remota decenas de PC Windows (MINIPC) desde una estacion central. Permite lanzar procesos, scripts y flujos de scraping (con Web Scraper o Playwright) en paralelo, recolectar resultados (CSV) y ver el estado de cada nodo.

## Objetivo
Eliminar las tareas manuales repetitivas (abrir navegador, cargar/ejecutar sitemaps, descargar CSV) y dar un canal seguro para ejecutar acciones predefinidas en multiples equipos dentro de la misma red.

## Componentes
- **ControlScraping.Agent** (Windows Service, .NET 8): servicio residente por nodo. Expone API HTTP segura para recibir ordenes, ejecutar procesos/acciones y servir archivos generados.
- **ControlScraping.Web** (ASP.NET Core): controlador central con UI web. Administra nodos, lanza acciones en paralelo, programa ejecuciones y consolida CSV. La UI permite editar nodos y configuración sin tocar JSON.
- **ControlScraping.Shared**: modelos y contratos comunes (requests, estados, nodos, acciones).

## Flujo resumido
1. El controlador mantiene la lista de nodos (IP, puerto, api key) y su estado (online/offline/busy, RTT).
2. Un operador elige nodos y acciones (ej.: agregar sitemap, ejecutar sitemap, abrir consola, descargar CSV, ejecutar proceso arbitrario).
3. El controlador envía ordenes concurrentes a los agentes (`/run`) y consulta progreso (`/status/{id}`).
4. Los agentes ejecutan usando Playwright/Selenium o procesos nativos, guardan logs y exponen los CSV en `/download`.
5. El controlador descarga los CSV a una carpeta central y muestra bitacora por nodo/accion.

## Tecnologias clave
- .NET 8 (Worker Service para el agente; ASP.NET Core con Razor Pages para el controlador).
- HTTP con autenticacion por api key (opcional mTLS).
- Ejecucion de procesos y scripts nativos en Windows (sin Playwright/Selenium en este alcance).

## Requisitos previos
- Windows 11 en todos los nodos y en la estacion central.
- .NET 8 Runtime/SDK instalado.
- Puerto TCP abierto en cada nodo (por defecto 9222) y regla de firewall para permitir trafico entrante desde la red interna.

## Puesta en marcha rapida (objetivo)
1. Desplegar el agente como servicio en cada nodo: `ControlScraping.Agent.exe` con `appsettings.json` (puerto, api key, ruta de descargas).
2. En el controlador, cargar nodos (alias, ip, puerto, api key) desde la UI de Configuración o editando `data/controller-nodes.json`.
3. Iniciar el controlador web, validar ping de nodos y lanzar la primera accion de prueba (`RunProcess: cmd /c echo hola`).
4. Las programaciones se guardan en `data/scheduled-actions.json` y sobreviven reinicios.

## Estructura del repositorio
- `ControlScraping.sln`
- `ControlScraping.Agent/` – servicio Windows con API para acciones y descargas.
- `ControlScraping.Web/` – controlador y UI web (administracion, orquestacion, bitacora).
- `ControlScraping.Shared/` – modelos compartidos.
- `README.md`, `Requirements.md`, `RoadMap.md` – documentacion del producto y plan.

## Seguridad
- Todas las llamadas del controlador al agente llevan `X-API-KEY`.
- Opcional: mTLS interno para endurecer el canal.
- Lista blanca de acciones/ejecutables permitidos en el agente; timeouts y captura de stdout/stderr.

## Proximos pasos inmediatos
- Implementar los contratos de accion base y el orquestador.
- Crear endpoints minimos: `/ping`, `/run`, `/status/{id}`, `/download`.
- Integrar Playwright en el agente para AddSitemap/RunSitemap/DownloadCsv.
