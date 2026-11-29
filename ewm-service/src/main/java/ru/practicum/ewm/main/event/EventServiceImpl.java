package ru.practicum.ewm.main.event;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.StatsService;
import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventShortDto;
import ru.practicum.ewm.main.event.dto.EventState;
import ru.practicum.ewm.main.event.dto.SortType;
import ru.practicum.ewm.main.exception.BadRequestException;
import ru.practicum.ewm.main.exception.NotFoundException;
import ru.practicum.ewm.main.request.PRCount;
import ru.practicum.ewm.main.request.ParticipationRequestRepository;
import ru.practicum.ewm.main.request.RequestStatus;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final ParticipationRequestRepository requestRepository;
    private final StatsService statsService;

    @Override
    public List<EventShortDto> getPublishedEvents(String text, List<Long> categories, Boolean paid, String rangeStart,
                                                  String rangeEnd, boolean onlyAvailable, SortType sort,
                                                  int from, int size, HttpServletRequest request) {
        LocalDateTime start = LocalDateTime.now();
        if (rangeStart != null) {
            start = LocalDateTime.parse(rangeStart, EventMapper.getFormatter());
        }
        LocalDateTime end = null;
        if (rangeEnd != null) {
            end = LocalDateTime.parse(rangeEnd, EventMapper.getFormatter());
            if (end.isBefore(start)) {
                throw new BadRequestException("RangeEnd должно быть позже RangeStart.");
            }
        }
        List<EventFullDto> events = eventRepository.findPublishedEventsByParameters(text, categories, paid, start, end)
                .stream().map(EventMapper::toEventFullDto).toList();
        List<Long> eventIds = events.stream().map(EventFullDto::getId).toList();
        statsService.saveHit(request, LocalDateTime.now().format(EventMapper.getFormatter()));
        Map<Long, Long> confirmedReqs = requestRepository
                .getConfirmedRequestsForEventsIn(eventIds, RequestStatus.CONFIRMED.name())
                .stream()
                .collect(Collectors.toMap(PRCount::getEventId, PRCount::getCount));
        Map<Long, Long> stats = statsService.getStats(eventIds);
        for (EventFullDto event : events) {
            event.setConfirmedRequests(confirmedReqs.getOrDefault(event.getId(), 0L));
            event.setViews(stats.getOrDefault(event.getId(), 0L));
        }
        if (sort == null || sort.equals(SortType.VIEWS)) {
            events = events.stream().sorted(Comparator.comparing(EventFullDto::getViews)).toList();
        } else {
            events = events.stream().sorted(Comparator.comparing(EventFullDto::getEventDate)).toList();
        }
        if (onlyAvailable) {
            events = events.stream()
                    .filter(event -> event.getParticipantLimit() == 0 ||
                            event.getParticipantLimit() > event.getConfirmedRequests())
                    .toList();
        }
        return events.stream()
                .skip(from)
                .limit(size)
                .map(EventMapper::toEventShortDto)
                .toList();
    }

    @Override
    public EventFullDto getEvent(long eventId, HttpServletRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));
        if (!event.getState().equals(EventState.PUBLISHED)) {
            throw new NotFoundException("Событие с id " + eventId + " не найдено.");
        }
        List<PRCount> reqs = requestRepository.getConfirmedRequestsForEventsIn(List.of(eventId), RequestStatus.CONFIRMED.name());
        Map<Long, Long> stats = statsService.getStats(List.of(eventId));
        EventFullDto eventDto = EventMapper.toEventFullDto(event);
        if (!reqs.isEmpty()) {
            eventDto.setConfirmedRequests(reqs.getFirst().getCount());
        }
        if (!stats.isEmpty()) {
            eventDto.setViews(stats.get(eventId));
        }
        statsService.saveHit(request, LocalDateTime.now().format(EventMapper.getFormatter()));
        return eventDto;
    }
}
