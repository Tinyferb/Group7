import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.List;
import java.util.Optional;
import scala.jdk.javaapi.OptionConverters;
import ScalaFunctions.SlotFinder;

public class Parser {
    private final List<Venue> venues;
    private final List<Event> events;

    public Parser(List<Venue> venues, List<Event> events) {
        this.venues = venues;
        this.events = events;
    }

    public List<Venue> getVenues() { return venues; }
    public List<Event> getEvents() { return events; }

    // Neutral API: Kotlin calls this
    public Optional<AbstractMap.SimpleEntry<Venue, LocalDateTime>> findAvailableSlot(
            int minCapacity, LocalDateTime earliestStart, long durationMinutes) {
        return OptionConverters.toJava(
                SlotFinder.compute(this, minCapacity, earliestStart, durationMinutes)
                        .map(tuple -> new AbstractMap.SimpleEntry<>(tuple._1, tuple._2))
        );
    }
}
