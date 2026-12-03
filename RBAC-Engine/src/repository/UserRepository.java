package repository;

import enums.Role;
import model.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * "Tabela" de usuários guardada em memória.
 * O repository é a única classe que sabe ONDE os dados estão; hoje é uma lista,
 * amanhã poderia ser um banco, e o resto do sistema não mudaria.
 */
public class UserRepository {

    // Map<chave, valor>: busca por id é direta, sem percorrer a lista inteira.
    private final Map<Integer, User> users;

    public UserRepository() {
        List<User> initialData = List.of(
                new User(1, "Ana Admin", "ana@escola.com", "admin123", Role.ADMINISTRATOR),
                new User(2, "Paulo Professor", "paulo@escola.com", "prof123", Role.PROFESSOR),
                new User(3, "Sara Student", "sara@escola.com", "aluno123", Role.STUDENT)
        );

        // Transforma a lista em Map usando o id de cada usuário como chave.
        this.users = initialData.stream()
                .collect(Collectors.toMap(User::id, Function.identity()));
    }

    /**
     * Optional evita retornar null: ou há um usuário dentro, ou a caixa está vazia.
     * Quem chama é OBRIGADO a tratar o caso "não encontrado".
     */
    public Optional<User> findById(int id) {
        return Optional.ofNullable(users.get(id));
    }
}
