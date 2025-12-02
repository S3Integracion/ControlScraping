# ControlScraping

Plataforma centralizada para orquestar y controlar de forma remota unas 30 computadoras (MINIPC) dedicadas a scraping web con la extensión de Chrome Web Scraper. El objetivo es eliminar tareas manuales repetitivas (carga/ejecución de sitemaps y descarga de CSV) y coordinar las ejecuciones desde un único punto.

## Características principales
- Control desde un solo programa instalado en todas las máquinas; comunicación por IP sobre la red interna.
- Acciones remotas reutilizables: agregar sitemaps, ejecutar sitemaps, abrir la consola de Web Scraper en una vista específica y descargar CSV generados.
- Selección granular de MINIPC mediante checkboxes y ejecución simultánea o programada mediante temporizador.
- Módulo de autenticación con roles (usuario y administrador); credenciales administradas en `passwd.data`.
- Interfaz de escritorio en Java Swing (WindowBuilder/Eclipse) pensada para operadores no técnicos.
- Capacidad de envío/recepción de archivos y directorios entre las MINIPC y la máquina central, solicitando los permisos del sistema según sea necesario.

## Arquitectura propuesta
- **Aplicación simétrica**: el mismo binario corre en cada MINIPC y en la estación central; el rol depende de la configuración (controlador vs. nodo).
- **Módulos**: interfaz (pantallas de login y panel principal), gestión de usuarios y roles, registro/estado de MINIPC, motor de acciones remotas, programador de tareas, y transporte de archivos.
- **Entidades de acción**: cada operación (cargar sitemap, ejecutar, abrir consola, descargar CSV) se modela como objeto reutilizable que puede ejecutarse on demand o según temporizador.
- **Integración con el SO**: ejecución de comandos locales para abrir Chrome, manipular archivos y solicitar permisos cuando se requiera.

## Requisitos previos
- Windows 11 25H2 en todas las máquinas.
- JDK 17 o superior. Eclipse IDE con WindowBuilder para desarrollo de la UI.
- Google Chrome con la extensión Web Scraper instalada y habilitada para descargas automáticas.
- Conectividad IP entre la estación central y cada MINIPC; reglas de firewall ajustadas para permitir la comunicación del programa.

## Uso (alto nivel)
1) Instalar el programa en la estación central y en cada MINIPC.
2) Configurar `passwd.data` con usuarios y administradores autorizados.
3) Registrar las IP de las MINIPC y validar su estado de conexión desde la interfaz.
4) Seleccionar las MINIPC mediante checkboxes y elegir las acciones de scraping a ejecutar.
5) Ejecutar de inmediato o definir un temporizador; monitorear progreso y descargar los CSV consolidados.

## Estructura del repositorio
- `src/control`: punto de entrada y lógica de inicialización.
- `src/interfaz`: pantallas generadas con WindowBuilder (login, principal y paneles de acciones).
- `bin`: salida compilada generada por Eclipse.

## Estado actual
Las pantallas base están definidas en Swing y sirven como cascarón para la lógica de negocio. Los detalles de comunicación de red, gestión de acciones y transferencia de archivos se implementarán en las próximas iteraciones (ver `RoadMap.md`).
