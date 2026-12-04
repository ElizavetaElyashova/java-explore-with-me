package ru.practicum.ewm.main.request;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ParticipationRequestRepository extends JpaRepository<ParticipationRequest, Long> {
    List<ParticipationRequest> findByRequester(long userId);

    @Query("select count(pr.id) from ParticipationRequest pr " +
            "where pr.eventId = ?1 " +
            "and pr.status = ?2")
    long getConfirmedRequestsForEvent(long eventId, String status);

    @Query("select new ru.practicum.ewm.main.request.PRCount(pr.eventId, count(pr.id) as count) " +
            "from ParticipationRequest pr " +
            "where pr.eventId in ?1 " +
            "and pr.status = ?2 " +
            "group by pr.eventId")
    List<PRCount> getConfirmedRequestsForEventsIn(List<Long> ids, String status);

    Optional<ParticipationRequest> findByRequesterAndEventId(long requester, long eventId);

    List<ParticipationRequest> findByEventId(long eventId);

    List<ParticipationRequest> findByIdIn(List<Long> ids);
}
