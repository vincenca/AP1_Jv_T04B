package ru.vincenca.tictactoe.domain.service;

import ru.vincenca.tictactoe.datasource.mapper.UserDataMapper;
import ru.vincenca.tictactoe.datasource.repository.UserRepository;
import ru.vincenca.tictactoe.domain.exception.UserNotFoundException;
import ru.vincenca.tictactoe.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public class UserService {

    private final UserRepository repository;
    private final UserDataMapper mapper;

    public UserService(UserRepository repository, UserDataMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public User register(String login, String password) {
        User user = new User(UUID.randomUUID(), login, password);

        repository.save(mapper.toData(user));

        return user;
    }

    public boolean existsByLogin(String login) {
        return repository.existsByLogin(login);
    }

    public Optional<User> findByLogin(String login) {
        return repository.findByLogin(login).map(mapper::toDomain);
    }

    public User getById(UUID uuid) {
        return repository.findById(uuid)
            .map(mapper::toDomain)
            .orElseThrow(() -> new UserNotFoundException("User with id " + uuid + " not found"));
    }
}
