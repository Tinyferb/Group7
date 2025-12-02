import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime

object Persistence {
    fun writeVenue(venues: List<Venue>, file: String = "venues.json") {
        val venuesJson = JSONArray()  // For an array of venues
        for (v in venues) {  // For each venue
            val venueObj = JSONObject()  // JSON objects are the venues, put each property in the JSON object
            venueObj.put("id", v.id)
            venueObj.put("name", v.name)
            venueObj.put("location", v.location)
            venueObj.put("capacity", v.capacity)
            venuesJson.put(venueObj)  // Put the JSON object in the JSON array
        }
        File(file).writeText(venuesJson.toString(2))  // Write JSON to file
    }

    fun readVenues(file: String = "venues.json"): List<Venue> {
        if (!File(file).exists()) return emptyList()  // List is empty if file does not exist
        val contents = JSONArray(File(file).bufferedReader().use { it.readText() })  // Read contents from JSON
        val venues = mutableListOf<Venue>()  // List of venues for the read venues to go into
        for (i in 0 until contents.length()) {  // Loop over each line
            val venueObj = contents.getJSONObject(i)  // Get the venue JSON object
            val venue = Venue(  // Create a venue object from the entries of the JSON object
                venueObj.getInt("id"),
                venueObj.getString("name"),
                venueObj.getString("location"),
                venueObj.getInt("capacity")
            )
            venues.add(venue)  // Add venue object to array of venues
        }
        return venues  // Pass the array of venues
    }

    fun writeEvents(events: List<Event>, file: String = "events.json") {
        val eventsJson = JSONArray()  // For an array of events
        for (e in events) {  // For each event
            val eventObj = JSONObject()  // JSON object are the events, put each property in the JSON object
            eventObj.put("id", e.id)
            eventObj.put("title", e.title)
            eventObj.put("startTime", e.startTime.toString())
            eventObj.put("durationMinutes", e.durationMinutes)
            eventObj.put("venue", e.venue.id)
            val attendeesJson = JSONArray()  // Array of attendee IDs
            for (p in e.attendees) {  // For each person attending
                attendeesJson.put(p.id)  // Put person ID into array
            }
            eventObj.put("attendees", attendeesJson)  // Put attendee IDs array in event object
            eventsJson.put(eventObj)  // Put the JSON object in the JSON array
        }
        File(file).writeText(eventsJson.toString(2))  // Write JSON to file
    }

    fun readEvents(venues: List<Venue>, people: List<Person>, file: String = "events.json"): List<Event> {
        if (!File(file).exists()) return emptyList()  // List is empty if file does not exist
        val contents = JSONArray(File(file).bufferedReader().use { it.readText() })  // Read contents from JSON
        val events = mutableListOf<Event>()  // List of events for the read events to go into
        for (i in 0 until contents.length()) {  // Loop over each line
            val eventObj = contents.getJSONObject(i)  // Get the event JSON object
            val venueId = eventObj.getInt("venue")  // Get venue ID
            val venue = venues.first { it.id == venueId }  // Find venue object by ID
            val attendeesArr = eventObj.getJSONArray("attendees")  // Get array of attendee IDs
            val attendees = mutableListOf<Person>()  // List of people attending
            for (j in 0 until attendeesArr.length()) {  // Loop over each attendee ID
                val personId = attendeesArr.getInt(j)  // Get person ID
                val person = people.first { it.id == personId }  // Find person object by ID
                attendees.add(person)  // Add person to attendees list
            }
            val event = Event(  // Create event object from entries of JSON object
                id=eventObj.getInt("id"),
                title=eventObj.getString("title"),
                startTime=LocalDateTime.parse(eventObj.getString("startTime")),
                durationMinutes=eventObj.getLong("durationMinutes"),
                venue=venue,
                attendees=attendees
            )
            events.add(event)  // Add event object to array of events
        }
        return events  // Pass the array of events
    }

    fun writePeople(people: List<Person>, file: String = "people.json") {
        val peopleJson = JSONArray()  // For an array of people
        for (p in people) {  // For each person
            val personObj = JSONObject()  // JSON objects are the people, put each property in the JSON object
            personObj.put("id", p.id)
            personObj.put("name", p.name)
            personObj.put("email", p.email)
            personObj.put("phoneNumber", p.phoneNumber)
            peopleJson.put(personObj)  // Put the JSON object in the JSON array
        }
        File(file).writeText(peopleJson.toString(2))  // Write JSON to file
    }

    fun readPeople(file: String = "people.json"): List<Person> {
        if (!File(file).exists()) return emptyList()  // List is empty if file does not exist
        val contents = JSONArray(File(file).bufferedReader().use { it.readText() })  // Read contents from JSON
        val people = mutableListOf<Person>()  // List of people for the read people to go into
        for (i in 0 until contents.length()) {  // Loop over each line
            val personObj = contents.getJSONObject(i)  // Get the person JSON object
            val person = Person(  // Create a person object from the entries of the JSON object
                personObj.getInt("id"),
                personObj.getString("name"),
                personObj.getString("email"),
                personObj.optString("phoneNumber", null)
            )
            people.add(person)  // Add person object to array of people
        }
        return people  // Pass the array of people
    }
}