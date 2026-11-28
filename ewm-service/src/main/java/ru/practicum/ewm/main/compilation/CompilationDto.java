package ru.practicum.ewm.main.compilation;

import lombok.Builder;
import lombok.Data;
import ru.practicum.ewm.main.event.dto.EventShortDto;

import java.util.Set;

@Data
@Builder
public class CompilationDto {
    private Set<EventShortDto> events;
    private long id;
    private boolean pinned;
    private String title;
}
