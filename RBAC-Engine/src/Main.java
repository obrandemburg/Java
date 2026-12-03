import com.sun.net.httpserver.HttpServer;
import handler.PermissionCheckHandler;
import repository.UserRepository;
import service.PermissionService;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * Ponto de entrada: monta as peças (repository -> service -> handler) e liga o servidor.
 * É o que o Spring faria por você; aqui fazemos "na mão" para entender o fluxo.
 */
public class Main {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        // Montagem de baixo para cima: cada camada recebe a de baixo.
        UserRepository userRepository = new UserRepository();
        PermissionService permissionService = new PermissionService(userRepository);
        PermissionCheckHandler checkHandler = new PermissionCheckHandler(permissionService);

        // Cria o servidor escutando na porta 8080 (0 = sem fila de conexões customizada).
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Registra: requisições para /permissions/check vão para o checkHandler.
        server.createContext("/permissions/check", checkHandler);

        server.start();
        System.out.println("Server running at http://localhost:" + PORT);
        System.out.println("POST /permissions/check  {\"userId\": 1, \"action\": \"CREATE_ROOM\"}");
    }
}
