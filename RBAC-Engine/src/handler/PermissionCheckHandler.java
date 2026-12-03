package handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import enums.Action;
import service.PermissionResult;
import service.PermissionService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handler = "controller" do HttpServer nativo.
 * Faz a ponte entre o mundo HTTP (texto, status, headers) e o service (objetos Java).
 * Ele NÃO decide permissões; só traduz a requisição e a resposta.
 */
public class PermissionCheckHandler implements HttpHandler {

    // Regex simples para extrair campos do JSON, já que não usamos biblioteca de JSON.
    // "userId"\s*:\s*(\d+)  -> procura  "userId": 1   e captura os dígitos
    private static final Pattern USER_ID = Pattern.compile("\"userId\"\\s*:\\s*(\\d+)");
    // "action"\s*:\s*"([A-Z_]+)" -> procura  "action": "CREATE_ROOM"  e captura o nome
    private static final Pattern ACTION = Pattern.compile("\"action\"\\s*:\\s*\"([A-Z_]+)\"");

    private final PermissionService permissionService;

    public PermissionCheckHandler(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    // Chamado pelo servidor a cada requisição que chegar na rota registrada.
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Só aceitamos POST nesta rota.
        if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, error("Method not allowed, use POST"));
            return;
        }

        // 1) Ler o corpo (bytes) e transformar em String.
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // 2) Extrair userId e action do JSON.
        Matcher userIdMatcher = USER_ID.matcher(body);
        Matcher actionMatcher = ACTION.matcher(body);

        if (!userIdMatcher.find() || !actionMatcher.find()) {
            send(exchange, 400, error("Body must be {\"userId\": 1, \"action\": \"CREATE_ROOM\"}"));
            return;
        }

        int userId = Integer.parseInt(userIdMatcher.group(1));

        // 3) Converter String -> Action. valueOf lança exceção se o nome não existir.
        Action action;
        try {
            action = Action.valueOf(actionMatcher.group(1));
        } catch (IllegalArgumentException e) {
            send(exchange, 400, error("Unknown action: " + actionMatcher.group(1)));
            return;
        }

        // 4) Perguntar ao motor RBAC.
        PermissionResult result = permissionService.check(userId, action);

        // 5) Traduzir o resultado para HTTP com uma switch expression + pattern matching.
        //    Cada "case" testa o TIPO do resultado e já cria a variável (a, d, n) com o conteúdo.
        //    Não há "default": como PermissionResult é sealed, o compilador garante que cobrimos tudo.
        switch (result) {
            case PermissionResult.Allowed a ->
                    send(exchange, 200, json(true, a.message()));
            case PermissionResult.Denied d ->
                    send(exchange, 403, json(false, d.message()));
            case PermissionResult.UserNotFound n ->
                    send(exchange, 404, error("User not found: " + n.userId()));
        }
    }

    // Monta o JSON de resposta. """ ... """ é um text block (string de várias linhas).
    private static String json(boolean allowed, String message) {
        return """
                {"allowed": %s, "message": "%s"}""".formatted(allowed, message);
    }

    private static String error(String message) {
        return """
                {"error": "%s"}""".formatted(message.replace("\"", "'"));
    }

    // Escreve status + corpo na resposta.
    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length); // cabeçalho: status e tamanho do corpo
        try (OutputStream out = exchange.getResponseBody()) { // try-with-resources fecha o stream sozinho
            out.write(bytes);
        }
    }
}
