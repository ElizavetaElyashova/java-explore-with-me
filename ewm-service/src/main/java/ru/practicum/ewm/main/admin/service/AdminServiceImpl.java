package ru.practicum.ewm.main.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.StatsService;
import ru.practicum.ewm.main.category.Category;
import ru.practicum.ewm.main.category.CategoryRepository;
import ru.practicum.ewm.main.category.dto.CategoryDto;
import ru.practicum.ewm.main.category.dto.NewCategoryDto;
import ru.practicum.ewm.main.compilation.Compilation;
import ru.practicum.ewm.main.compilation.CompilationMapper;
import ru.practicum.ewm.main.compilation.CompilationRepository;
import ru.practicum.ewm.main.compilation.dto.CompilationDto;
import ru.practicum.ewm.main.compilation.dto.NewCompilationDto;
import ru.practicum.ewm.main.compilation.dto.UpdateCompilationRequest;
import ru.practicum.ewm.main.event.Event;
import ru.practicum.ewm.main.event.EventMapper;
import ru.practicum.ewm.main.event.EventRepository;
import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventState;
import ru.practicum.ewm.main.event.dto.StateActionAdmin;
import ru.practicum.ewm.main.event.dto.UpdateEventAdminRequest;
import ru.practicum.ewm.main.exception.BadRequestException;
import ru.practicum.ewm.main.exception.ConflictException;
import ru.practicum.ewm.main.exception.DuplicatedDataException;
import ru.practicum.ewm.main.exception.NotFoundException;
import ru.practicum.ewm.main.request.PRCount;
import ru.practicum.ewm.main.request.ParticipationRequestRepository;
import ru.practicum.ewm.main.request.RequestStatus;
import ru.practicum.ewm.main.user.UserMapper;
import ru.practicum.ewm.main.user.UserRepository;
import ru.practicum.ewm.main.user.dto.NewUserRequest;
import ru.practicum.ewm.main.user.dto.UserDto;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final ParticipationRequestRepository requestRepository;
    private final StatsService statsService;
    private final CompilationRepository compilationRepository;

    @Override
    public List<UserDto> getUsers(List<Long> ids, int from, int size) {
        List<UserDto> users;
        if (ids == null || ids.isEmpty()) {
            users = userRepository.findAllUsers(size, from).stream()
                    .map(UserMapper::toUserDto)
                    .toList();
        } else {
            users = userRepository.findByIdIn(ids).stream()
                    .map(UserMapper::toUserDto)
                    .toList();
        }
        return users;
    }

    @Override
    public UserDto postUser(NewUserRequest newUser) {
        if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            throw new DuplicatedDataException("Пользователь с таким email уже существует.");
        }
        return UserMapper.toUserDto(userRepository.save(UserMapper.toUser(newUser)));
    }

    @Override
    public void deleteUser(long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден."));
        userRepository.deleteById(userId);
    }

    @Override
    public CategoryDto postCategory(NewCategoryDto newCategoryDto) {
        return CategoryDto.to(
                categoryRepository.save(
                        NewCategoryDto.from(newCategoryDto)
                )
        );
    }

    @Override
    public void deleteCategory(long catId) {
        categoryRepository.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id " + catId + " не найдена."));
        if (eventRepository.findByCategoryId(catId).isEmpty()) {
            categoryRepository.deleteById(catId);
        } else {
            throw new ConflictException("Нельзя удалить категорию, в которой есть события.");
        }
    }

    @Override
    public CategoryDto patchCategory(long catId, CategoryDto categoryDto) {
        Category cat = categoryRepository.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id " + catId + " не найдена."));
        cat.setName(categoryDto.getName());
        return CategoryDto.to(categoryRepository.save(cat));
    }

    @Override
    public List<EventFullDto> getEvents(List<Long> users, List<EventState> states, List<Long> categories,
                                        String rangeStart, String rangeEnd, int from, int size) {
        LocalDateTime start = null;
        if (rangeStart != null) {
            start = LocalDateTime.parse(rangeStart, EventMapper.getFormatter());
        }
        LocalDateTime end = null;
        if (rangeEnd != null) {
            end = LocalDateTime.parse(rangeEnd, EventMapper.getFormatter());
        }
        List<String> eventStates = null;
        if (states != null) {
            eventStates = states.stream().map(e -> String.valueOf(e.ordinal())).toList();
        }
        List<EventFullDto> events = eventRepository
                .findEventsByParameters(users, eventStates, categories, start, end, size, from)
                .stream()
                .map(EventMapper::toEventFullDto)
                .toList();
        List<Long> eventIds = events.stream().map(EventFullDto::getId).toList();
        Map<Long, Long> confirmedReqs = requestRepository
                .getConfirmedRequestsForEventsIn(eventIds, RequestStatus.CONFIRMED.name())
                .stream()
                .collect(Collectors.toMap(PRCount::getEventId, PRCount::getCount));
        Map<Long, Long> stats = statsService.getStats(eventIds);
        for (EventFullDto event : events) {
            event.setConfirmedRequests(confirmedReqs.getOrDefault(event.getId(), 0L));
            event.setViews(stats.getOrDefault(event.getId(), 0L));
        }
        return events;
    }

    @Override
    public EventFullDto patchEvent(long eventId, UpdateEventAdminRequest updateEventAdminRequest) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено."));

        if (updateEventAdminRequest.getStateAction() != null) {
            if (updateEventAdminRequest.getStateAction().equals(StateActionAdmin.PUBLISH_EVENT)) {
                if (event.getState().equals(EventState.PENDING)) {
                    event.setState(EventState.PUBLISHED);
                    event.setPublishedOn(LocalDateTime.parse(
                            LocalDateTime.now().format(EventMapper.getFormatter()), EventMapper.getFormatter()));
                } else {
                    throw new ConflictException("Нельзя опубликовать событие, " +
                            "потому что оно находится в неверном состоянии: " + event.getState());
                }
            } else {
                if (event.getState().equals(EventState.PUBLISHED)) {
                    throw new ConflictException("Нельзя отклонить событие, " +
                            "потому что оно находится в неверном состоянии: " + event.getState());
                } else {
                    event.setState(EventState.CANCELED);
                }
            }
        }

        if (updateEventAdminRequest.getAnnotation() != null) {
            event.setAnnotation(updateEventAdminRequest.getAnnotation());
        }
        if (updateEventAdminRequest.getCategory() != null) {
            Category cat = categoryRepository.findById(updateEventAdminRequest.getCategory())
                    .orElseThrow(() -> new NotFoundException("Категория с id " + updateEventAdminRequest.getCategory() + " не найдена."));
            event.setCategory(cat);
        }
        if (updateEventAdminRequest.getDescription() != null) {
            event.setDescription(updateEventAdminRequest.getDescription());
        }
        if (updateEventAdminRequest.getEventDate() != null) {
            if (LocalDateTime.parse(updateEventAdminRequest.getEventDate(), EventMapper.getFormatter())
                    .isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Дата события не может быть в прошлом.");
            }
            if (event.getPublishedOn() != null) {
                if (!event.getPublishedOn().plusHours(1).isBefore(
                        LocalDateTime.parse(updateEventAdminRequest.getEventDate(), EventMapper.getFormatter()))) {
                    throw new ConflictException("Дата начала события должна быть не ранее чем за час от даты публикации.");
                }
            }
            event.setEventDate(LocalDateTime.parse(updateEventAdminRequest.getEventDate(), EventMapper.getFormatter()));
        }
        if (updateEventAdminRequest.getLocation() != null) {
            event.setLocation(updateEventAdminRequest.getLocation());
        }
        if (updateEventAdminRequest.getPaid() != null) {
            event.setPaid(updateEventAdminRequest.getPaid());
        }
        if (updateEventAdminRequest.getParticipantLimit() != null) {
            event.setParticipantLimit(updateEventAdminRequest.getParticipantLimit());
        }
        if (updateEventAdminRequest.getRequestModeration() != null) {
            event.setRequestModeration(updateEventAdminRequest.getRequestModeration());
        }
        if (updateEventAdminRequest.getTitle() != null) {
            event.setTitle(updateEventAdminRequest.getTitle());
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
    public CompilationDto postCompilation(NewCompilationDto newCompilationDto) {
        Compilation newComp = CompilationMapper.toCompilation(newCompilationDto);
        Set<Event> events = new HashSet<>();
        if (newCompilationDto.getEvents() != null) {
            for (Long eventId : newCompilationDto.getEvents()) {
                events.add(eventRepository.findById(eventId)
                        .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено.")));
            }
        }
        newComp.setEvents(events);
        return CompilationMapper.toCompilationDto(compilationRepository.save(newComp));
    }

    @Override
    public void deleteCompilation(long compId) {
        compilationRepository.findById(compId)
                .orElseThrow(() -> new NotFoundException("Подборка с id " + compId + " не найдена."));
        compilationRepository.deleteById(compId);
    }

    @Override
    public CompilationDto patchCompilation(long compId, UpdateCompilationRequest updateCompilationRequest) {
        Compilation comp = compilationRepository.findById(compId)
                .orElseThrow(() -> new NotFoundException("Подборка с id " + compId + " не найдена."));
        if (updateCompilationRequest.getEvents() != null) {
            Set<Event> events = new HashSet<>();
            for (Long eventId : updateCompilationRequest.getEvents()) {
                events.add(eventRepository.findById(eventId)
                        .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено.")));
            }
            comp.setEvents(events);
        }
        if (updateCompilationRequest.getPinned() != null) {
            comp.setPinned(updateCompilationRequest.getPinned());
        }
        if (updateCompilationRequest.getTitle() != null) {
            comp.setTitle(updateCompilationRequest.getTitle());
        }
        return CompilationMapper.toCompilationDto(compilationRepository.save(comp));
    }
}
