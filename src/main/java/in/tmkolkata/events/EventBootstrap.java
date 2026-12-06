package in.tmkolkata.events;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class EventBootstrap implements CommandLineRunner {

  private static final ZoneId KOLKATA_TIME = ZoneId.of("Asia/Kolkata");
  private final EventJpaRepository eventJpaRepository;

  public EventBootstrap(EventJpaRepository eventJpaRepository) {
    this.eventJpaRepository = eventJpaRepository;
  }

  @Override
  public void run(String... args) {
    if (!eventJpaRepository.findByPublishedTrueAndEventDateAfterOrderByEventDateAsc(Instant.now()).isEmpty()) {
      return;
    }

    eventJpaRepository.save(new EventEntity(
        "Bhadreswar Center Introductory Session",
        "Bhadreswar",
        "In-Person",
        nextOccurrence(DayOfWeek.SUNDAY, 17, 0),
        "Bhadreswar Center | Active In-Person Center",
        "A free introductory talk at the local Transcendental Meditation center.",
        30,
        true,
        Instant.now()
    ));

    eventJpaRepository.save(new EventEntity(
        "Online Intro Session",
        "Online",
        "Virtual",
        nextOccurrence(DayOfWeek.FRIDAY, 20, 30),
        "Online",
        "Friday 8:30 PM IST.",
        100,
        true,
        Instant.now()
    ));
  }

  private Instant nextOccurrence(DayOfWeek dayOfWeek, int hour, int minute) {
    ZonedDateTime candidate = ZonedDateTime.now(KOLKATA_TIME)
        .withHour(hour)
        .withMinute(minute)
        .withSecond(0)
        .withNano(0);
    int daysAhead = (dayOfWeek.getValue() - candidate.getDayOfWeek().getValue() + 7) % 7;
    if (daysAhead == 0 && !candidate.isAfter(ZonedDateTime.now(KOLKATA_TIME))) {
      daysAhead = 7;
    }
    return candidate.plusDays(daysAhead).toInstant();
  }
}
