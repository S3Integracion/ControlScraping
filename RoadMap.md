# Roadmap ControlScraping (.NET 8)

Plan incremental para entregar el controlador y el agente en .NET 8.

## Principios
- Agente y controlador desacoplados por contratos claros (Shared).
- Seguridad minima desde el inicio (api key, lista blanca, timeouts).
- Acciones como componentes reutilizables; facil agregar nuevas.
- Despliegue sencillo en Windows (self-contained, servicio).

## Fases
- **Fase 0: Fundamentos**
  - Crear solucion .NET 8 (Agent, Web, Shared).
  - Configurar Serilog y appsettings por entorno.
  - Scripts de build/publish para Windows x64 self-contained.
- **Fase 1: Agente minimo**
  - Endpoints `/ping`, `/run`, `/status/{id}`.
  - Ejecucion de procesos con timeout y captura de stdout/stderr.
  - API key obligatoria y lista blanca de ejecutables/acciones.
- **Fase 2: Controlador minimo**
  - Catalogo de nodos (alias, ip, puerto, api key).
  - Ping concurrente y tabla de estado (online/offline/busy, RTT).
  - Lanzar `RunProcess` en paralelo y mostrar progreso/logs.
- **Fase 3: Acciones de scraping/procesos**
  - Implementar AddSitemap, RunSitemap, OpenConsole, DownloadCsv usando procesos/scripts nativos en el agente.
  - Servir archivos en `/download`.
- **Fase 4: Programacion y orquestacion**
  - Temporizador/cron para acciones diferidas.
  - Limite de concurrencia y reintentos con backoff.
  - Cancelacion de acciones pendientes.
- **Fase 5: Seguridad y transferencia**
  - mTLS opcional; rotacion de api keys.
  - Validacion de rutas y tamanos de archivo; firma de respuestas.
  - Persistir programaciones en disco para sobrevivir reinicios (implementado).
- **Fase 6: Observabilidad y UX**
  - Auditoria por nodo/accion/usuario.
  - Alertas basicas al finalizar lotes o en errores.
  - Refinar UI (filtros, descargas centralizadas, resumen por lote).

## Hitos de exito
- Controlador lanza `RunProcess` en 3 nodos y obtiene stdout/stderr.
- Acciones de Web Scraper corren en paralelo y generan CSV recuperados centralmente.
- Programacion de un lote diferido funciona sin intervencion manual durante un turno completo.
