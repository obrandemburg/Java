package service;

import enums.Action;
import model.User;
import repository.UserRepository;

import java.util.Optional;

/**
 * O "motor" RBAC. Não sabe nada de HTTP nem de JSON: recebe dados Java e devolve um resultado.
 */
public class PermissionService {

    private final UserRepository userRepository;

    // Injeção de dependência: quem cria o service entrega o repository pronto.
    public PermissionService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public PermissionResult check(int userId, Action action) {
        Optional<User> found = userRepository.findById(userId);

        if (found.isEmpty()) {
            return new PermissionResult.UserNotFound(userId);
        }

        User user = found.get();

        if (user.role().can(action)) {
            return new PermissionResult.Allowed(
                    user.name() + " (" + user.role() + ") can execute " + action);
        }
        return new PermissionResult.Denied(
                user.name() + " (" + user.role() + ") cannot execute " + action);
    }
}
