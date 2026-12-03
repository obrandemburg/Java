package enums;

import java.util.Set;

import static enums.Action.*; // permite escrever CREATE_ROOM em vez de Action.CREATE_ROOM

/**
 * Cargos do sistema. Cada constante carrega a sua própria lista de permissões.
 * É aqui que fica a "matriz de permissões": uma linha por cargo.
 */
public enum Role {

    // Cada constante chama o construtor abaixo, passando o Set de ações permitidas.
    // Set.of(...) cria um conjunto IMUTÁVEL (não dá para adicionar/remover depois).
    ADMINISTRATOR(Set.of(
            CREATE_ROOM,
            CREATE_RESERVATION,
            APPROVE_RESERVATION,
            VIEW_HISTORY,
            CREATE_RECURRING_RESERVATION
    )),

    // Professor: tudo, menos CREATE_ROOM
    PROFESSOR(Set.of(
            CREATE_RESERVATION,
            APPROVE_RESERVATION,
            VIEW_HISTORY,
            CREATE_RECURRING_RESERVATION
    )),

    // Estudante: somente reserva comum e histórico
    STUDENT(Set.of(
            CREATE_RESERVATION,
            VIEW_HISTORY
    ));

    // Campo privado e final: cada cargo guarda o seu Set e ninguém o troca depois.
    private final Set<Action> permissions;

    // Construtor de enum é sempre privado (implícito). Quem o chama são as linhas acima.
    Role(Set<Action> permissions) {
        this.permissions = permissions;
    }

    /** Pergunta central do RBAC: "este cargo pode executar esta ação?" */
    public boolean can(Action action) {
        return permissions.contains(action);
    }
}
