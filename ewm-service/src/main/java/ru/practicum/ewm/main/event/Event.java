package ru.practicum.ewm.main.event;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.practicum.ewm.main.category.Category;
import ru.practicum.ewm.main.event.dto.EventState;
import ru.practicum.ewm.main.user.User;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String annotation;
    @ManyToOne
    private Category category;
    private LocalDateTime createdOn;
    private String description;
    private LocalDateTime eventDate;
    @ManyToOne
    private User initiator;
    @ElementCollection
    @CollectionTable(name = "event_location", joinColumns = @JoinColumn(name = "event_id"))
    @MapKeyColumn(name = "key")
    @Column(name = "value")
    private Map<String, Float> location;
    private Boolean paid;
    private Integer participantLimit;
    private LocalDateTime publishedOn;
    private Boolean requestModeration;
    private EventState state;
    private String title;
}
