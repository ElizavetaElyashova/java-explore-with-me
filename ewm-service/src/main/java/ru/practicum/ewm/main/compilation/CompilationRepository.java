package ru.practicum.ewm.main.compilation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CompilationRepository extends JpaRepository<Compilation, Long> {
    @Query(nativeQuery = true,
            value = "SELECT * FROM CATEGORIES " +
                    "WHERE pinned = ?1 " +
                    "LIMIT ?2 OFFSET ?3")
    List<Compilation> findAllByPinned(boolean pinned, int size, int from);
}
