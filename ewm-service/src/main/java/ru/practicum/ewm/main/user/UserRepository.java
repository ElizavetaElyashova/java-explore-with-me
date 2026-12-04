package ru.practicum.ewm.main.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    User save(User user);

    void deleteById(long id);

    Optional<User> findById(long id);

    List<User> findByIdIn(List<Integer> ids);

    Optional<User> findByEmail(String email);

    @Query(nativeQuery = true,
            value = "SELECT * FROM USERS LIMIT ?1 OFFSET ?2")
    List<User> findAllUsers(int size, int from);
}
