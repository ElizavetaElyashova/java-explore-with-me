package ru.practicum.ewm.main.user.service;

import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventShortDto;
import ru.practicum.ewm.main.event.dto.NewEventDto;
import ru.practicum.ewm.main.event.dto.UpdateEventUserRequest;
import ru.practicum.ewm.main.request.EventRequestStatusUpdateRequest;
import ru.practicum.ewm.main.request.EventRequestStatusUpdateResult;
import ru.practicum.ewm.main.request.ParticipationRequestDto;
import ru.practicum.ewm.main.user.dto.UserShortDto;

import java.util.List;

public interface UserService {

    List<EventShortDto> getUserEvents(long userId, int from, int size);

    EventFullDto postNewEvent(NewEventDto newEventDto, long userId);

    EventFullDto getUserEvent(long userId, long eventId);

    List<ParticipationRequestDto> getUserRequests(long userId);

    ParticipationRequestDto postNewRequest(long userId, long eventId);

    ParticipationRequestDto cancelRequest(long userId, long requestId);

    EventFullDto patchEvent(long userId, long eventId, UpdateEventUserRequest updateEventUserRequest);

    List<ParticipationRequestDto> getParticipationRequestsForEvent(long userId, long eventId);

    EventRequestStatusUpdateResult patchParticipationRequests(long userId, long eventId, EventRequestStatusUpdateRequest request);

    void postSubscription(long userId, long otherUserId);

    void deleteSubscription(long userId, long otherUserId);

    List<UserShortDto> getSubscriptions(long userId);

    List<EventShortDto> getSubscriptionEvents(long userId, int size, int from);

    List<UserShortDto> getSubscribers(long userId);
}
