package ru.practicum.ewm.main.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Category save(Category category);

    Optional<Category> findById(long id);

    void deleteById(long id);

    @Query(nativeQuery = true,
            value = "SELECT * FROM CATEGORIES LIMIT ?1 OFFSET ?2")
    List<Category> findAllCategories(int size, int from);
}
