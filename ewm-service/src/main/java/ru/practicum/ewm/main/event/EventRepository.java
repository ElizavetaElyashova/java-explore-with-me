package ru.practicum.ewm.main.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = """
            SELECT e.* FROM events e 
            WHERE e.initiator_id = CAST(:userId AS bigint)
            LIMIT :size OFFSET :from
            """, nativeQuery = true)
    List<Event> findByInitiator(@Param("userId") long userId,
                                @Param("size") int size,
                                @Param("from") int from);

    @Query(value = """
                SELECT e.* FROM events e
                WHERE (CAST(:users AS bigint[]) IS NULL OR e.initiator_id = ANY(CAST(:users AS bigint[])))
                  AND (CAST(:states AS varchar[]) IS NULL OR e.state = ANY(CAST(:states AS varchar[])))
                  AND (CAST(:categories AS bigint[]) IS NULL OR e.category_id = ANY(CAST(:categories AS bigint[])))
                  AND (CAST(:rangeStart AS timestamp) IS NULL OR e.event_date > CAST(:rangeStart AS timestamp))
                  AND (CAST(:rangeEnd AS timestamp) IS NULL OR e.event_date < CAST(:rangeEnd AS timestamp))
                ORDER BY e.id ASC
                LIMIT :size OFFSET :from
            """, nativeQuery = true)
    List<Event> findEventsByParameters(@Param("users") List<Long> users,
                                       @Param("states") List<String> states,
                                       @Param("categories") List<Long> categories,
                                       @Param("rangeStart") LocalDateTime rangeStart,
                                       @Param("rangeEnd") LocalDateTime rangeEnd,
                                       @Param("size") int size,
                                       @Param("from") int from);

    @Query(value = """
                SELECT e.* FROM events e
                WHERE ((CAST(:text AS varchar) IS NULL) 
                    OR (LOWER(e.annotation) LIKE LOWER(CONCAT('%', CAST(:text AS varchar), '%'))) 
                    OR (LOWER(e.description) LIKE LOWER(CONCAT('%', CAST(:text AS varchar), '%'))))                                 
                AND (CAST(:categories AS bigint[]) IS NULL OR e.category_id = ANY(CAST(:categories AS bigint[])))
                AND (CAST(:paid AS boolean) IS NULL OR e.paid = CAST(:paid AS boolean) 
                AND (CAST(:rangeStart AS timestamp) IS NULL OR e.event_date > CAST(:rangeStart AS timestamp))
                AND (CAST(:rangeEnd AS timestamp) IS NULL OR e.event_date < CAST(:rangeEnd AS timestamp))
            """, nativeQuery = true)
    List<Event> findPublishedEventsByParameters(@Param("text") String text,
                                                @Param("categories") List<Long> categories,
                                                @Param("paid") Boolean paid,
                                                @Param("rangeStart") LocalDateTime rangeStart,
                                                @Param("rangeEnd") LocalDateTime rangeEnd);

    List<Event> findByCategoryId(long categoryId);
}
