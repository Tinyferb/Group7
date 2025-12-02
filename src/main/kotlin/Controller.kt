import java.time.LocalDateTime

class Controller {
    val venues = mutableListOf<Venue>()  // Mutable list of Venue objects
    val events = mutableListOf<Event>()  // Mutable list of Event objects
    val people = mutableListOf<Person>()  // Mutable list of Person objects

    init {
        venues.addAll(Persistence.readVenues())  // Loads all venues from JSON file
        people.addAll(Persistence.readPeople())  // Loads all people from JSON file
        events.addAll(Persistence.readEvents(venues, people))  // Loads all events from JSON file
    }

    fun createVenue(name: String, location: String, capacity: Int) {
        venues.add(Venue(name=name, location=location, capacity=capacity))  // Add to venues array
        Persistence.writeVenue(venues)  // Write to venues JSON file
    }

    fun createEvent(
        title: String,
        startTime: LocalDateTime,
        durationMinutes: Long,
        venue: Venue,
        attendees: MutableList<Person>
    ) {
        events.add(Event(title=title, startTime=startTime, durationMinutes=durationMinutes,
            venue=venue, attendees=attendees))  // Add to venues array
        Persistence.writeEvents(events)  // Write to events JSON file
    }

    fun createPerson(name: String, email: String, phoneNumber: String?) {
        people.add(Person(name=name, email=email, phoneNumber=phoneNumber))  // Add to person array
        Persistence.writePeople(people)  // Write to person JSON file
    }
}