package ru.vincenca.tictactoe.datasource.repository;

import ru.vincenca.tictactoe.datasource.model.UserData;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends CrudRepository<UserData, UUID> {
    @Query("select case when count(u) > 0 then true else false end from UserData u where u.login = :login")

    boolean existsByLogin(@Param("login") String login);

    Optional<UserData> findByLogin(String login);
}