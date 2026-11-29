package ru.practicum.ewm.main.request;

import lombok.Builder;
import lombok.Data;
import ru.practicum.ewm.main.event.EventMapper;

@Data
@Builder
public class ParticipationRequestDto {
    private String created;
    private long event;
    private long id;
    private long requester;
    private RequestStatus status;

    public static ParticipationRequestDto to(ParticipationRequest req) {
        return ParticipationRequestDto.builder()
                .created(req.getCreated().format(EventMapper.getFormatter()))
                .event(req.getEventId())
                .id(req.getId())
                .requester(req.getRequester())
                .status(RequestStatus.valueOf(req.getStatus()))
                .build();
    }
}
