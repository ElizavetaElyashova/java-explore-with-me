package ru.practicum.ewm.main;

import dto.EndpointHitDto;
import dto.ViewStatsDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.event.EventMapper;
import ru.practicum.ewm.stats.client.StatsClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final StatsClient statsClient;

    public void saveHit(HttpServletRequest request, String timestamp) {
        String app = "ewm-main-service";
        EndpointHitDto hit = EndpointHitDto.builder()
                .app(app)
                .uri(request.getRequestURI())
                .ip(request.getRemoteAddr())
                .timestamp(timestamp)
                .build();
        statsClient.postHit(hit);
    }

    public Map<Long, Long> getStats(List<Long> eventIds) {
        List<String> uris = eventIds.stream().map(id -> "/events/" + id).toList();
        String start = "1970-01-01 00:00:00";
        String end = LocalDateTime.now().plusDays(2).format(EventMapper.getFormatter());
        ViewStatsDto[] response = statsClient.getStats(start, end, uris, false);
        Map<Long, Long> idHits = new HashMap<>();
        for (ViewStatsDto vsd : response) {
            idHits.put(
                    Long.parseLong(vsd.getUri().substring("/events/".length())),
                    vsd.getHits()
            );
        }
        return idHits;
    }

}
