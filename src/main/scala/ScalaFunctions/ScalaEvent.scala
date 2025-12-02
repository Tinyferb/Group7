package ScalaFunctions

import java.time.LocalDateTime

case class ScalaEvent(event: Event) {
  def start: LocalDateTime = event.getStartTime
  def duration: Long = event.getDurationMinutes
  def end: LocalDateTime = start.plusMinutes(duration)
  def venueId: Int = event.getVenue.getId
}

object SlotFinder {
  def compute(parser: Parser, minCapacity: Int, earliestStart: LocalDateTime, duration: Long): Option[(Venue, LocalDateTime)] = {
    val scalaEvents = parser.getEvents.asScala.toList.map(ScalaEvent)
    val venues = parser.getVenues.asScala.toList

    venues
      .filter(_.getCapacity >= minCapacity)
      .map { v =>
        val vEvents = scalaEvents.filter(_.venueId == v.getId)
        val start = vEvents.sortBy(_.start).foldLeft(earliestStart) { (candidate, e) =>
          val end = candidate.plusMinutes(duration)
          if (candidate.isBefore(e.end) && e.start.isBefore(end)) e.end else candidate
        }
        (v, start)
      }
      .sortBy(_._2)
      .headOption
  }
}
