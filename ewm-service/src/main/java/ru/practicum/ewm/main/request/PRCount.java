package ru.practicum.ewm.main.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PRCount {
    private long eventId;
    private long count;
}
