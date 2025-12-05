package network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import automatizacion.AutomationAction;
import entidad.NodeInfo;

public class RemoteNodeClient {
    private static final int TIMEOUT_MS = 4000;

    public String execute(NodeInfo node, List<AutomationAction> actions, String url) throws IOException {
        String endpoint = String.format("http://%s:%d/action", node.getEndpoint().getIp(), node.getEndpoint().getPort());
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        String body = buildBody(actions, url);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream(),
                StandardCharsets.UTF_8));
        String response = reader.lines().collect(Collectors.joining("\n"));
        reader.close();
        if (status < 200 || status >= 300) {
            throw new IOException("Respuesta " + status + ": " + response);
        }
        return response;
    }

    private String buildBody(List<AutomationAction> actions, String url) {
        String actionCodes = actions.stream().map(AutomationAction::code).collect(Collectors.joining(","));
        return "url=" + URLEncoder.encode(url, StandardCharsets.UTF_8)
                + "&actions=" + URLEncoder.encode(actionCodes, StandardCharsets.UTF_8);
    }
}
