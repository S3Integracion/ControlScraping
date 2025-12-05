# ControlScraping

Plataforma centralizada para orquestar y controlar de forma remota unas 30 computadoras (MINIPC) dedicadas a scraping web con la extension de Chrome Web Scraper. El objetivo es eliminar tareas manuales repetitivas (carga/ejecucion de sitemaps y descarga de CSV) y coordinar las ejecuciones desde un unico punto.

## Caracteristicas principales
- Control desde un solo programa instalado en todas las maquinas; comunicacion por IP sobre la red interna.
- Acciones remotas reutilizables: agregar sitemaps, ejecutar sitemaps, abrir la consola de Web Scraper en una vista especifica y descargar CSV generados.
- Seleccion granular de MINIPC mediante casillas y ejecucion simultanea o programada mediante temporizador.
- Modulo de autenticacion con roles (usuario y administrador); credenciales administradas en `passwd.data`.
- Interfaz de escritorio en Java Swing pensada para operadores no tecnicos.
- Capacidad de envio/recepcion de archivos y directorios entre las MINIPC y la maquina central, solicitando los permisos del sistema segun sea necesario.

## Arquitectura propuesta
- **Aplicacion simetrica**: el mismo binario corre en cada MINIPC y en la estacion central; el rol depende de la configuracion (controlador vs. nodo).
- **Modulos**: interfaz (pantallas de login y panel principal), gestion de usuarios y roles, registro/estado de MINIPC, motor de acciones remotas, programador de tareas y transporte de archivos.
- **Entidades de accion**: cada operacion (cargar sitemap, ejecutar, abrir consola, descargar CSV) se modela como objeto reutilizable que puede ejecutarse on demand o segun temporizador.
- **Integracion con el SO**: ejecucion de comandos locales para abrir Chrome, manipular archivos y solicitar permisos cuando se requiera.

## Requisitos previos
- Windows 11 25H2 en todas las maquinas.
- JDK 17 o superior. Eclipse IDE con WindowBuilder para desarrollo de la UI.
- Google Chrome con la extension Web Scraper instalada y habilitada para descargas automaticas.
- Conectividad IP entre la estacion central y cada MINIPC; reglas de firewall ajustadas para permitir la comunicacion del programa.

## Uso rapido
1) Configurar credenciales en `passwd.data` (usuario:hash_sha256:rol). Se incluyen ejemplos: `admin/admin` (rol ADMIN) y `operador/1234` (rol USER).
2) Registrar las IP en `nodes.data` con el formato `alias:ip:puerto`. Se incluyen nodos de ejemplo.
3) En cada MINIPC, ejecutar en modo nodo: `java control.Main node` (abre servidor HTTP en el puerto configurado y espera ordenes).
4) En la estacion central, ejecutar `java control.Main`, iniciar sesion y validar el estado de las MINIPC con el boton "Refrescar estado".
5) Seleccionar las MINIPC mediante la tabla, elegir las acciones de scraping a ejecutar y lanzar "Ejecutar ahora" o programar con el temporizador.
6) Revisar la bitacora para ver el resultado de cada accion por nodo.

## Estructura del repositorio
- `src/control`: punto de entrada y servicios (auth, nodos, health-check).
- `src/interfaz`: pantallas en Swing (login y panel principal, incluye alta/baja de nodos).
- `src/automatizacion`: utilidades para automatizar Web Scraper en Windows (Robot, comandos y scripts de ejemplo).
- `src/entidad`: modelos de dominio (usuarios, nodos, sesiones).
- `passwd.data`: usuarios y roles (hash SHA-256).
- `nodes.data`: configuracion de MINIPC (alias, IP y puerto).

## Estado actual
- Login funcional con bloqueo por intentos fallidos y roles basicos.
- Panel principal con listado de MINIPC, seleccion masiva, refresco de estado y bitacora.
- Motor de acciones remotas: la estacion central envía peticiones HTTP a cada nodo (`java control.Main node`). Cada accion editable esta definida como una clase en `src/automatizacion`:
  - `AddSitemapAction`, `RunSitemapAction`, `OpenConsoleAction`, `DownloadCsvAction`.
- El soporte de transferencia de archivos (CSV centralizado) se implementara en la siguiente iteracion (ver `RoadMap.md`).
