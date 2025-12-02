import java.time.LocalDateTime

data class Venue(val id: Int = counter++, val name: String, val location: String, val capacity: Int) {
    init {
        require(name.isNotBlank()) { "Name cannot be empty" }  // Names cannot be empty
        require(capacity > 0) { "Capacity must be greater than 0" }  // Capacity must be > 0
        require(location.isNotBlank()) { "Location cannot be empty" }  // Location cannot be empty

    }
    companion object {
        private var counter: Int = 0  // Static variable counter for IDs
    }
}

data class Person(val id: Int = counter++, val name: String, val email: String, val phoneNumber: String? = null) {
    init {
        require(name.isNotBlank()) { "Name cannot be empty" }  // Name cannot be empty
        require(email.isNotBlank()) { "Email cannot be empty" }  // Email cannot be empty
    }
    companion object {
        private var counter: Int = 0  // Static variable counter for IDs
    }
}

data class Event(
    val id: Int = counter++,  // ID increases for each new person
    val title: String,
    val startTime: LocalDateTime,
    val durationMinutes: Long,
    val venue: Venue,
    val attendees: MutableList<Person> = mutableListOf()  // Event has mutable list of people
) {
    init {
        require(title.isNotBlank()) { "Title cannot be empty" }  // Title cannot be empty
        require(durationMinutes > 0) { "Duration must be greater than 0" }  // Duration must be greater than 0 minutes
    }
    companion object {
        private var counter: Int = 0  // Static variable counter for IDs
    }

    private fun isFull(): Boolean {
        return attendees.size >= venue.capacity  // Returns true if the event cannot take any more people
    }

    fun addAttendee(p: Person) {
        require(!isFull()) { "Event capacity is full" }  // should fail if full
        require(p !in attendees) { "Person is already attending the event" }  // should fail if they are already attending
        attendees.add(p)  // Then adds person to event
    }
}