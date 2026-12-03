package enums;

/**
 * Todas as ações que o sistema controla.
 * Um enum é um conjunto FIXO de constantes: não dá para criar uma ação nova em tempo de execução,
 * e o compilador avisa se você escrever um nome errado.
 */
public enum Action {
    CREATE_ROOM,
    CREATE_RESERVATION,
    APPROVE_RESERVATION,
    VIEW_HISTORY,
    CREATE_RECURRING_RESERVATION
}
