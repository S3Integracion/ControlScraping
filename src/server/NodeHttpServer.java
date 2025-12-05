package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import automatizacion.AddSitemapAction;
import automatizacion.AutomationAction;
import automatizacion.AutomationException;
import automatizacion.AutomationRuntime;
import automatizacion.DownloadCsvAction;
import automatizacion.OpenConsoleAction;
import automatizacion.RunSitemapAction;
import entidad.NodeEndpoint;
import entidad.NodeInfo;
import entidad.NodeStatus;

public class NodeHttpServer {
    public static final int DEFAULT_PORT = 9222;

    private final int port;
    private HttpServer server;

    public NodeHttpServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/ping", new PingHandler());
        server.createContext("/action", new ActionHandler());
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Nodo escuchando en puerto " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static class PingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Metodo no permitido");
                return;
            }
            sendResponse(exchange, 200, "pong");
        }
    }

    private static class ActionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Metodo no permitido");
                return;
            }
            String body = readBody(exchange);
            Map<String, String> params = parseForm(body);
            String url = params.getOrDefault("url", "");
            String actionsParam = params.getOrDefault("actions", "");
            if (actionsParam.isEmpty()) {
                sendResponse(exchange, 400, "Sin acciones");
                return;
            }
            List<AutomationAction> actions = resolveActions(actionsParam);
            if (actions.isEmpty()) {
                sendResponse(exchange, 400, "Acciones desconocidas");
                return;
            }
            String alias = "local-node";
            String ip = resolveLocalIp();
            NodeInfo node = new NodeInfo(new NodeEndpoint(alias, ip, DEFAULT_PORT), NodeStatus.UNKNOWN, -1);

            StringBuilder logBuilder = new StringBuilder();
            try {
                AutomationRuntime runtime = new AutomationRuntime(url, msg -> logBuilder.append(msg), "controlscraping_node.log");
                for (AutomationAction action : actions) {
                    logBuilder.append("[").append(alias).append("] ").append(action.name()).append("...\n");
                    action.execute(runtime, node);
                }
                sendResponse(exchange, 200, logBuilder.toString());
            } catch (AutomationException e) {
                logBuilder.append("Error: ").append(e.getMessage());
                sendResponse(exchange, 500, logBuilder.toString());
            }
        }

        private List<AutomationAction> resolveActions(String actionsParam) {
            List<AutomationAction> list = new ArrayList<>();
            String[] parts = actionsParam.split(",");
            for (String raw : parts) {
                String code = raw.trim().toLowerCase();
                switch (code) {
                    case "addsitemap":
                        list.add(new AddSitemapAction());
                        break;
                    case "runsitemap":
                        list.add(new RunSitemapAction());
                        break;
                    case "openconsole":
                        list.add(new OpenConsoleAction());
                        break;
                    case "downloadcsv":
                        list.add(new DownloadCsvAction());
                        break;
                    default:
                        break;
                }
            }
            return list;
        }

        private String readBody(HttpExchange exchange) throws IOException {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            }
        }

        private Map<String, String> parseForm(String body) {
            Map<String, String> params = new HashMap<>();
            if (body == null || body.isEmpty()) {
                return params;
            }
            String[] pairs = body.split("&");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                    params.put(key, value);
                }
            }
            return params;
        }

        private String resolveLocalIp() {
            try {
                return InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                return "127.0.0.1";
            }
        }
    }

    private static void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
