package service;

/**
 * Os três resultados possíveis de uma verificação de permissão.
 *
 * "sealed" = só os tipos listados em "permits" podem implementar esta interface.
 * Vantagem: o compilador SABE que não existe um quarto resultado, então um switch
 * sobre PermissionResult não precisa de "default" e dá erro se você esquecer um caso.
 *
 * Cada resultado é um record pequeno, que carrega só a informação que interessa.
 */
public sealed interface PermissionResult {

    record Allowed(String message) implements PermissionResult { }

    record Denied(String message) implements PermissionResult { }

    record UserNotFound(int userId) implements PermissionResult { }
}
