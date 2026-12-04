package ru.practicum.ewm.main.event;

import jakarta.servlet.http.HttpServletRequest;
import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventShortDto;
import ru.practicum.ewm.main.event.dto.SortType;

import java.util.List;

public interface EventService {
    List<EventShortDto> getPublishedEvents(String text, List<Long> categories, Boolean paid, String rangeStart, String rangeEnd, boolean onlyAvailable,
                                           SortType sort, int from, int size, HttpServletRequest request);

    EventFullDto getEvent(long eventId, HttpServletRequest request);
}
