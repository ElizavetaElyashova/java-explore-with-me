package ru.practicum.ewm.main.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByUserIdAndSubscriberId(long userId, long subscriberId);

    List<Subscription> findBySubscriberId(long subscriberId);

    List<Subscription> findByUserId(long userId);
}
