package model;

import enums.Role;

/**
 * Um record é uma classe imutável só para carregar dados.
 * O compilador gera sozinho: construtor, getters (id(), name()...), equals, hashCode e toString.
 *
 * O campo "role" é a chave secundária: aponta para uma constante do enum Role
 * (em um banco de dados seria a coluna role_id apontando para a tabela de cargos).
 */
public record User(int id, String name, String email, String password, Role role) {
}
