package ru.practicum.ewm.main.request;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ParticipationRequestDto {
    private LocalDateTime created;
    private long event;
    private long id;
    private long requester;
    private RequestStatus status;

    public static ParticipationRequestDto to(ParticipationRequest req) {
        return ParticipationRequestDto.builder()
                .created(req.getCreated())
                .event(req.getEventId())
                .id(req.getId())
                .requester(req.getRequester())
                .status(RequestStatus.valueOf(req.getStatus()))
                .build();
    }
}
