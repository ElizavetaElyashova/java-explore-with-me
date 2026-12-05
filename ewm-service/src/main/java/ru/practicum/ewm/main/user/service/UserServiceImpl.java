package ru.practicum.ewm.main.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.StatsService;
import ru.practicum.ewm.main.category.Category;
import ru.practicum.ewm.main.category.CategoryRepository;
import ru.practicum.ewm.main.event.Event;
import ru.practicum.ewm.main.event.EventMapper;
import ru.practicum.ewm.main.event.EventRepository;
import ru.practicum.ewm.main.event.dto.*;
import ru.practicum.ewm.main.exception.*;
import ru.practicum.ewm.main.request.*;
import ru.practicum.ewm.main.subscription.Subscription;
import ru.practicum.ewm.main.subscription.SubscriptionRepository;
import ru.practicum.ewm.main.user.User;
import ru.practicum.ewm.main.user.UserMapper;
import ru.practicum.ewm.main.user.UserRepository;
import ru.practicum.ewm.main.user.dto.UserShortDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ParticipationRequestRepository requestRepository;
    private final CategoryRepository categoryRepository;
    private final StatsService statsService;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    public List<EventShortDto> getUserEvents(long userId, int from, int size) {
        checkUserExists(userId);
        List<EventShortDto> events = eventRepository.findByInitiator(userId, size, from)
                .stream().map(EventMapper::toEventShortDto).toList();
        List<Long> eventIds = events.stream().map(EventShortDto::getId).toList();
        Map<Long, Long> confirmedReqs = requestRepository
                .getConfirmedRequestsForEventsIn(eventIds, RequestStatus.CONFIRMED.name())
                .stream()
                .collect(Collectors.toMap(PRCount::getEventId, PRCount::getCount));
        Map<Long, Long> stats = statsService.getStats(eventIds);
        for (EventShortDto event : events) {
            event.setConfirmedRequests(confirmedReqs.getOrDefault(event.getId(), 0L));
            event.setViews(stats.getOrDefault(event.getId(), 0L));
        }
        return events;
    }

    @Override
    public EventFullDto postNewEvent(NewEventDto newEventDto, long userId) {
        Category category = categoryRepository.findById(newEventDto.getCategory())
                .orElseThrow(() -> new NotFoundException("Категория с id " + newEventDto.getCategory() + " не найдена."));
        User initiator = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден."));
        Event newEvent = EventMapper.toEvent(newEventDto);
        if (LocalDateTime.parse(newEventDto.getEventDate(), EventMapper.getFormatter()).isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Дата события не может быть в прошлом.");
        }
        if (LocalDateTime.parse(LocalDateTime.now().format(EventMapper.getFormatter()), EventMapper.getFormatter())
                .plusHours(2).isAfter(LocalDateTime.parse(newEventDto.getEventDate(), EventMapper.getFormatter()))) {
            throw new ConflictException("Дата и время, на которые намечено событие, не может быть раньше, " +
                    "чем через два часа от текущего момента.");
        }
        if (newEvent.getRequestModeration() == null) {
            newEvent.setRequestModeration(true);
        }
        newEvent.setCategory(category);
        newEvent.setCreatedOn(LocalDateTime.parse(LocalDateTime.now().format(EventMapper.getFormatter()),
                EventMapper.getFormatter()));
        newEvent.setInitiator(initiator);
        newEvent.setState(EventState.PENDING);
        return EventMapper.toEventFullDto(eventRepository.save(newEvent));
    }

    @Override
    public EventFullDto getUserEvent(long userId, long eventId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден."));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));
        if (event.getInitiator().getId() != userId) {
            throw new AccessForbiddenException("Событие может посмотреть только его создатель.");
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
        return eventDto;
    }

    @Override
    public List<ParticipationRequestDto> getUserRequests(long userId) {
        checkUserExists(userId);
        return requestRepository.findByRequester(userId).stream()
                .map(ParticipationRequestDto::to)
                .toList();
    }

    @Override
    public ParticipationRequestDto postNewRequest(long userId, long eventId) {
        checkUserExists(userId);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));
        if (userId == event.getInitiator().getId()) {
            throw new ConflictException("Пользователь не может участвовать в собственном событии.");
        }
        if (!event.getState().equals(EventState.PUBLISHED)) {
            throw new ConflictException("Событие еще не опубликовано.");
        }
        if (event.getParticipantLimit() > 0) {
            if (requestRepository.getConfirmedRequestsForEvent(eventId, RequestStatus.CONFIRMED.name()) == event.getParticipantLimit()) {
                throw new ConflictException("Количество участников достигло лимита.");
            }
        }
        if (requestRepository.findByRequesterAndEventId(userId, eventId).isPresent()) {
            throw new DuplicatedDataException("Такой запрос уже создан.");
        }
        ParticipationRequest newRequest = ParticipationRequest.builder()
                .created(LocalDateTime.now())
                .eventId(eventId)
                .requester(userId)
                .status(!event.getRequestModeration() || event.getParticipantLimit() == 0 ? RequestStatus.CONFIRMED.name()
                        : RequestStatus.PENDING.name())
                .build();
        return ParticipationRequestDto.to(requestRepository.save(newRequest));
    }

    @Override
    public ParticipationRequestDto cancelRequest(long userId, long requestId) {
        checkUserExists(userId);
        ParticipationRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос с id " + requestId + " не найден."));
        if (req.getRequester() == userId) {
            req.setStatus(RequestStatus.CANCELED.name());
        } else {
            throw new AccessForbiddenException("Пользователь может отменить только принадлежащую ему заявку.");
        }
        return ParticipationRequestDto.to(requestRepository.save(req));
    }

    @Override
    public EventFullDto patchEvent(long userId, long eventId, UpdateEventUserRequest updateEventUserRequest) {
        checkUserExists(userId);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));

        if (event.getInitiator().getId() != userId) {
            throw new AccessForbiddenException("Событие может изменить только его создатель.");
        }

        if (event.getState().equals(EventState.PUBLISHED)) {
            throw new ConflictException("Нельзя изменить уже опубликованное событие.");
        } else {
            if (updateEventUserRequest.getStateAction() != null) {
                if (updateEventUserRequest.getStateAction().equals(StateActionUser.SEND_TO_REVIEW)) {
                    event.setState(EventState.PENDING);
                } else {
                    event.setState(EventState.CANCELED);
                }
            }
        }

        if (updateEventUserRequest.getAnnotation() != null) {
            event.setAnnotation(updateEventUserRequest.getAnnotation());
        }
        if (updateEventUserRequest.getCategory() != null) {
            Category cat = categoryRepository.findById(updateEventUserRequest.getCategory())
                    .orElseThrow(() -> new NotFoundException("Категория с id " + updateEventUserRequest.getCategory() + " не найдена."));
            event.setCategory(cat);
        }
        if (updateEventUserRequest.getDescription() != null) {
            event.setDescription(updateEventUserRequest.getDescription());
        }
        if (updateEventUserRequest.getEventDate() != null) {
            if (LocalDateTime.parse(updateEventUserRequest.getEventDate(), EventMapper.getFormatter())
                    .isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Дата события не может быть в прошлом.");
            }
            if (LocalDateTime.parse(updateEventUserRequest.getEventDate(), EventMapper.getFormatter())
                    .minusHours(2).isBefore(LocalDateTime.now())) {
                throw new ConflictException("Дата начала события должна быть не ранее чем за два часа от текущего момента.");
            }
            event.setEventDate(LocalDateTime.parse(updateEventUserRequest.getEventDate(), EventMapper.getFormatter()));
        }
        if (updateEventUserRequest.getLocation() != null) {
            event.setLocation(updateEventUserRequest.getLocation());
        }
        if (updateEventUserRequest.getPaid() != null) {
            event.setPaid(updateEventUserRequest.getPaid());
        }
        if (updateEventUserRequest.getParticipantLimit() != null) {
            event.setParticipantLimit(updateEventUserRequest.getParticipantLimit());
        }
        if (updateEventUserRequest.getRequestModeration() != null) {
            event.setRequestModeration(updateEventUserRequest.getRequestModeration());
        }
        if (updateEventUserRequest.getTitle() != null) {
            event.setTitle(updateEventUserRequest.getTitle());
        }
        List<PRCount> reqs = requestRepository.getConfirmedRequestsForEventsIn(List.of(eventId), RequestStatus.CONFIRMED.name());
        Map<Long, Long> stats = statsService.getStats(List.of(eventId));
        EventFullDto patchedEvent = EventMapper.toEventFullDto(eventRepository.save(event));
        if (!reqs.isEmpty()) {
            patchedEvent.setConfirmedRequests(reqs.getFirst().getCount());
        }
        if (!stats.isEmpty()) {
            patchedEvent.setViews(stats.get(eventId));
        }
        return patchedEvent;
    }

    @Override
    public List<ParticipationRequestDto> getParticipationRequestsForEvent(long userId, long eventId) {
        checkUserExists(userId);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));

        if (event.getInitiator().getId() != userId) {
            throw new AccessForbiddenException("Посмотреть заявки на участие в событии может только его создатель.");
        }

        return requestRepository.findByEventId(eventId).stream()
                .map(ParticipationRequestDto::to).toList();
    }

    @Override
    public EventRequestStatusUpdateResult patchParticipationRequests(long userId, long eventId, EventRequestStatusUpdateRequest request) {
        checkUserExists(userId);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));

        if (event.getInitiator().getId() != userId) {
            throw new AccessForbiddenException("Редактировать заявки на участие в событии может только его создатель.");
        }

        if (event.getParticipantLimit() == 0 || !event.getRequestModeration()) {
            return new EventRequestStatusUpdateResult();
        }

        List<ParticipationRequest> requests = requestRepository.findByIdIn(request.getRequestIds());
        EventRequestStatusUpdateResult result = new EventRequestStatusUpdateResult();
        result.setConfirmedRequests(new ArrayList<>());
        result.setRejectedRequests(new ArrayList<>());
        if (request.getStatus().equals(RequestStatus.REJECTED)) {
            for (ParticipationRequest req : requests) {
                if (req.getEventId() != eventId) {
                    throw new AccessForbiddenException("Нельзя изменить заявку на чужое событие.");
                }
                if (req.getStatus().equals(RequestStatus.PENDING.name())) {
                    req.setStatus(RequestStatus.REJECTED.name());
                    result.getRejectedRequests()
                            .add(ParticipationRequestDto.to(requestRepository.save(req)));
                } else {
                    throw new ConflictException("Изменить можно только запрос, находящийся в состоянии ожидания.");
                }
            }
        } else {
            long reqsNumber = event.getParticipantLimit() - requestRepository.getConfirmedRequestsForEvent(eventId, RequestStatus.CONFIRMED.name());
            boolean limitOverflow = false;
            for (ParticipationRequest req : requests) {
                if (req.getEventId() != eventId) {
                    throw new AccessForbiddenException("Нельзя изменить заявку на чужое событие.");
                }
                if (req.getStatus().equals(RequestStatus.PENDING.name())) {
                    if (reqsNumber > 0) {
                        req.setStatus(RequestStatus.CONFIRMED.name());
                        result.getConfirmedRequests()
                                .add(ParticipationRequestDto.to(requestRepository.save(req)));
                        reqsNumber--;
                    } else {
                        limitOverflow = true;
                        req.setStatus(RequestStatus.REJECTED.name());
                        result.getRejectedRequests()
                                .add(ParticipationRequestDto.to(requestRepository.save(req)));
                    }
                } else {
                    throw new ConflictException("Изменить можно только запрос, находящийся в состоянии ожидания.");
                }
            }
            if (reqsNumber == 0) {
                List<ParticipationRequest> toBeRejectedReqs = requestRepository.findByEventId(eventId);
                for (ParticipationRequest req : toBeRejectedReqs) {
                    if (req.getStatus().equals(RequestStatus.PENDING.name())) {
                        req.setStatus(RequestStatus.REJECTED.name());
                        requestRepository.save(req);
                    }
                }
            }
            if (limitOverflow) {
                throw new ConflictException("Лимит на участие уже достигнут.");
            }
        }
        return result;
    }

    @Override
    public void postSubscription(long userId, long otherUserId) {
        checkUserExists(userId);
        checkUserExists(otherUserId);
        if (userId == otherUserId) {
            throw new ConflictException("Пользователь не может подписаться на самого себя.");
        }
        if (subscriptionRepository.findByUserIdAndSubscriberId(otherUserId, userId).isPresent()) {
            throw new DuplicatedDataException("Пользователь с id " + userId + " уже подписан на пользователя с id " + otherUserId + ".");
        } else {
            subscriptionRepository.save(Subscription.builder()
                    .userId(otherUserId).subscriberId(userId).build());
        }
    }

    @Override
    public void deleteSubscription(long subscriberId, long userId) {
        checkUserExists(subscriberId);
        checkUserExists(userId);
        Subscription sub = subscriptionRepository.findByUserIdAndSubscriberId(userId, subscriberId).orElseThrow(
                () -> new NotFoundException("Пользователь с id " + subscriberId +
                        " не подписан на пользователя с id " + userId + "."));
        subscriptionRepository.deleteById(sub.getId());
    }

    @Override
    public List<UserShortDto> getSubscriptions(long userId) {
        checkUserExists(userId);
        List<Long> subIds = subscriptionRepository.findBySubscriberId(userId)
                .stream()
                .map(Subscription::getUserId)
                .toList();
        return userRepository.findByIdIn(subIds)
                .stream()
                .map(UserMapper::toUserShortDto)
                .toList();
    }

    @Override
    public List<EventShortDto> getSubscriptionEvents(long userId, int size, int from) {
        checkUserExists(userId);
        List<Long> subIds = subscriptionRepository.findBySubscriberId(userId)
                .stream()
                .map(Subscription::getUserId)
                .toList();
        List<EventShortDto> events = eventRepository.findEventsByParameters(subIds,
                        List.of(String.valueOf(EventState.PUBLISHED.ordinal())),
                        null, null, null, size, from).stream()
                .map(EventMapper::toEventShortDto).toList();
        List<Long> eventIds = events.stream().map(EventShortDto::getId).toList();
        Map<Long, Long> confirmedReqs = requestRepository
                .getConfirmedRequestsForEventsIn(eventIds, RequestStatus.CONFIRMED.name())
                .stream()
                .collect(Collectors.toMap(PRCount::getEventId, PRCount::getCount));
        Map<Long, Long> stats = statsService.getStats(eventIds);
        for (EventShortDto event : events) {
            event.setConfirmedRequests(confirmedReqs.getOrDefault(event.getId(), 0L));
            event.setViews(stats.getOrDefault(event.getId(), 0L));
        }
        return events;
    }

    @Override
    public List<UserShortDto> getSubscribers(long userId) {
        checkUserExists(userId);
        List<Long> subIds = subscriptionRepository.findByUserId(userId).stream()
                .map(Subscription::getSubscriberId).toList();
        return userRepository.findByIdIn(subIds).stream()
                .map(UserMapper::toUserShortDto).toList();
    }

    private void checkUserExists(long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден."));
    }
}
