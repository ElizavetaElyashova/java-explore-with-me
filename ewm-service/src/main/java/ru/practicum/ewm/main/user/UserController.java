package ru.practicum.ewm.main.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventShortDto;
import ru.practicum.ewm.main.event.dto.NewEventDto;
import ru.practicum.ewm.main.event.dto.UpdateEventUserRequest;
import ru.practicum.ewm.main.request.EventRequestStatusUpdateRequest;
import ru.practicum.ewm.main.request.EventRequestStatusUpdateResult;
import ru.practicum.ewm.main.request.ParticipationRequestDto;
import ru.practicum.ewm.main.user.dto.UserShortDto;
import ru.practicum.ewm.main.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping(path = "/users")
@RequiredArgsConstructor
@Validated
public class UserController {
    private final UserService userService;

    //events
    @GetMapping("/{userId}/events")
    public List<EventShortDto> getUserEvents(@PathVariable long userId,
                                             @RequestParam(required = false, defaultValue = "0") int from,
                                             @RequestParam(required = false, defaultValue = "10") int size) {
        return userService.getUserEvents(userId, from, size);
    }

    @PostMapping("/{userId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventFullDto postNewEvent(@PathVariable long userId, @RequestBody @Valid NewEventDto newEventDto) {
        return userService.postNewEvent(newEventDto, userId);
    }

    @GetMapping("/{userId}/events/{eventId}")
    public EventFullDto getUserEvent(@PathVariable long userId, @PathVariable long eventId) {
        return userService.getUserEvent(userId, eventId);
    }

    @PatchMapping("/{userId}/events/{eventId}")
    public EventFullDto patchEvent(@RequestBody @Valid UpdateEventUserRequest updateEventUserRequest,
                                   @PathVariable long userId,
                                   @PathVariable long eventId) {
        return userService.patchEvent(userId, eventId, updateEventUserRequest);
    }

    @GetMapping("/{userId}/events/{eventId}/requests")
    public List<ParticipationRequestDto> getParticipationRequestsForEvent(@PathVariable long userId,
                                                                          @PathVariable long eventId) {
        return userService.getParticipationRequestsForEvent(userId, eventId);
    }

    @PatchMapping("/{userId}/events/{eventId}/requests")
    public EventRequestStatusUpdateResult patchParticipationRequests(@RequestBody EventRequestStatusUpdateRequest request,
                                                                     @PathVariable long userId, @PathVariable long eventId) {
        return userService.patchParticipationRequests(userId, eventId, request);
    }

    //requests
    @GetMapping("/{userId}/requests")
    public List<ParticipationRequestDto> getUserRequests(@PathVariable long userId) {
        return userService.getUserRequests(userId);
    }

    @PostMapping("/{userId}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipationRequestDto postNewRequest(@PathVariable long userId, @RequestParam long eventId) {
        return userService.postNewRequest(userId, eventId);
    }

    @PatchMapping("/{userId}/requests/{requestId}/cancel")
    public ParticipationRequestDto cancelRequest(@PathVariable long userId, @PathVariable long requestId) {
        return userService.cancelRequest(userId, requestId);
    }

    //subscriptions

    @PostMapping("/{userId}/subscriptions/{otherUserId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void postSubscription(@PathVariable long userId, @PathVariable long otherUserId) {
        userService.postSubscription(userId, otherUserId);
    }

    @DeleteMapping("/{userId}/subscriptions/{otherUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubscription(@PathVariable long userId, @PathVariable long otherUserId) {
        userService.deleteSubscription(userId, otherUserId);
    }

    @GetMapping("/{userId}/subscriptions")
    public List<UserShortDto> getSubscriptions(@PathVariable long userId) {
        return userService.getSubscriptions(userId);
    }

    @GetMapping("/{userId}/subscriptions/events")
    public List<EventShortDto> getSubscriptionEvents(@PathVariable long userId,
                                                     @RequestParam(required = false, defaultValue = "0") int from,
                                                     @RequestParam(required = false, defaultValue = "10") int size) {
        return userService.getSubscriptionEvents(userId, size, from);
    }

    //subscribers
    @DeleteMapping("/{userId}/subscriptions/subscribers/{subscriberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubscriber(@PathVariable long userId, @PathVariable long subscriberId) {
        userService.deleteSubscription(subscriberId, userId);
    }

    @GetMapping("/{userId}/subscriptions/subscribers")
    public List<UserShortDto> getSubscribers(@PathVariable long userId) {
        return userService.getSubscribers(userId);
    }
}
