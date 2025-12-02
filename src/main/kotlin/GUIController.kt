import java.time.LocalDateTime
import java.time.LocalDate
import scala.jdk.javaapi.CollectionConverters
import com.github.lgooddatepicker.optionalusertools.DateVetoPolicy
import com.github.lgooddatepicker.optionalusertools.TimeVetoPolicy
import java.awt.Component
import java.time.LocalTime
import javax.swing.*
import javax.swing.text.AttributeSet
import javax.swing.text.DocumentFilter
import javax.swing.JTextField
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener
import javax.swing.table.DefaultTableModel
import javax.swing.text.AbstractDocument


class GUIController(private val control: Controller) {

    private val ui = GUI()
    private val sfPopup = SlotFinderGUI()
    private val dialog = JDialog()

    init {
        registerParticipants()
        registerVenue()
        createEvent()
        slotFinder()
        eventViewer()
        eventScheduler()
    }

    enum class Filter {
        INTEGER,
        LETTER,
        ALPHANUMERIC
    }

    class InputFilter(private val validation: Filter) : DocumentFilter() {
        private val emailSymbols = setOf('@', '.', '-', '!')
        private fun isValid(text: String): Boolean {
            return when (validation) {
                Filter.INTEGER ->
                    text.all { it.isDigit() }

                Filter.LETTER ->
                    text.all { it.isLetter() || it in " " }

                Filter.ALPHANUMERIC ->
                    text.all { it.isLetterOrDigit() || it in emailSymbols }
            }
        }

        override fun insertString(fb: FilterBypass, offset: Int, text: String, attr: AttributeSet?) {
            if (isValid(text)) {
                super.insertString(fb, offset, text, attr)
            }
        }

        override fun replace(fb: FilterBypass, offset: Int, length: Int, text: String?, attrs: AttributeSet?) {
            if (text == null || isValid(text)) {
                super.replace(fb, offset, length, text, attrs)
            }
        }
    }

    private fun JTextField.filter(filter: DocumentFilter) {
        (this.document as AbstractDocument).documentFilter = filter
    }

    private fun registerParticipants() {
        ui.registerParticipantsButton.addActionListener {
            showPanel(ui.registerParticipantsPanel)
        }

        ui.nameField.filter(InputFilter(Filter.LETTER))
        ui.phoneField.filter(InputFilter(Filter.INTEGER))
        ui.emailField.filter(InputFilter(Filter.ALPHANUMERIC))

        ui.submitButton.addActionListener {
            val name = ui.nameField.text.trim()
            val email = ui.emailField.text.trim()
            val phone = ui.phoneField.text.trim().ifEmpty { null }
            if (name.isNotEmpty() && email.isNotEmpty()) {
                control.createPerson(name, email, phone)
                clearFields(ui.registerParticipantsPanel)
            } else {
                JOptionPane.showMessageDialog(null, "Fields are incomplete")
            }
        }
        ui.backButton.addActionListener { showPanel(ui.eventAppPanel) }
    }

    private fun registerVenue() {
        ui.registerVenueButton.addActionListener {
            showPanel(ui.registerVenuePanel)
        }

        ui.venueNameField.filter(InputFilter(Filter.LETTER))
        ui.locationField.filter(InputFilter(Filter.LETTER))
        ui.capacityField.filter(InputFilter(Filter.INTEGER))

        ui.submitButton1.addActionListener {
            val name = ui.venueNameField.text.trim()
            val location = ui.locationField.text.trim()
            val capacity = ui.capacityField.text.trim()
            if (name.isNotEmpty() && location.isNotEmpty() && capacity.isNotEmpty()) {
                control.createVenue(name, location, capacity.toInt())
                clearFields(ui.registerVenuePanel)
            } else {
                JOptionPane.showMessageDialog(null, "Fields are incomplete")
            }
        }
        ui.backButton1.addActionListener { showPanel(ui.eventAppPanel) }
    }

    private fun createEvent() {
        ui.eventTitleField.filter(InputFilter(Filter.LETTER))
        ui.durationField.filter(InputFilter(Filter.INTEGER))
        ui.createEventButton.addActionListener {
            showPanel(ui.createEventPanel)
            refreshVenueComboBox()
        }

        fun updateVenueDetails() {
            val selectedIndex = ui.venueComboBox.selectedIndex
            if (selectedIndex == -1) return
            val selectedVenue = control.venues[selectedIndex]
            ui.eventCapacityLabel.text = selectedVenue.capacity.toString()

            val bookedTimeRanges = control.events
                .filter { it.venue == selectedVenue }
                .map { event ->
                    val start = event.startTime
                    val end = event.startTime.plusMinutes(event.durationMinutes)
                    start to end
                }

            ui.eventDateTimePicker.datePicker.settings.vetoPolicy =
                DateVetoPolicy { date -> !date.isBefore(LocalDate.now()) }

            ui.eventDateTimePicker.timePicker.settings.vetoPolicy =
                TimeVetoPolicy { time ->
                    val date = ui.eventDateTimePicker.datePicker.date ?: return@TimeVetoPolicy false
                    val start = LocalDateTime.of(date, time)

                    if (start.isBefore(LocalDateTime.now())) return@TimeVetoPolicy false

                    val durationMinutes = ui.durationField.text.toLongOrNull() ?: return@TimeVetoPolicy false
                    val end = start.plusMinutes(durationMinutes)
                    val endOfDay = LocalDateTime.of(date, LocalTime.MAX)

                    if (end.isAfter(endOfDay)) return@TimeVetoPolicy false

                    val overlaps = bookedTimeRanges.any { (bookedStart, bookedEnd) ->
                        start < bookedEnd && end > bookedStart
                    }
                    return@TimeVetoPolicy !overlaps
                }
        }

        ui.durationField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent) = resetTime()
            override fun removeUpdate(e: DocumentEvent) = resetTime()
            override fun changedUpdate(e: DocumentEvent) = resetTime()
            private fun resetTime() {
                ui.eventDateTimePicker.timePicker.time = null
            }
        })

        ui.venueComboBox.addActionListener { updateVenueDetails() }
        updateVenueDetails()

        ui.slotFinderButton.addActionListener {
            if (ui.durationField.text.isNotBlank()) {
                showPopup()
            } else {
                JOptionPane.showMessageDialog(null, "Enter a duration")
            }
        }

        ui.submitButton2.addActionListener {
            val selectedVenueIndex = ui.venueComboBox.selectedIndex
            val title = ui.eventTitleField.text.trim()
            val durationText = ui.durationField.text.trim()
            val date = ui.eventDateTimePicker.datePicker.date
            val time = ui.eventDateTimePicker.timePicker.time

            if (selectedVenueIndex >= 0 && date != null && time != null && title.isNotEmpty() && durationText.isNotEmpty()) {
                val venue = control.venues[selectedVenueIndex]
                val startTime = LocalDateTime.of(date.year, date.monthValue, date.dayOfMonth, time.hour, time.minute)
                val durationMinutes = durationText.toLong()

                if (durationMinutes <= 1440) {
                    control.createEvent(title, startTime, durationMinutes, venue, mutableListOf())
                    clearFields(ui.createEventPanel)
                    ui.eventDateTimePicker.clear()
                } else {
                    JOptionPane.showMessageDialog(null, "Duration cannot be longer than 24 hours")
                }
            } else {
                JOptionPane.showMessageDialog(null, "Fields are incomplete")
            }
        }
        ui.backButton2.addActionListener { showPanel(ui.eventAppPanel) }
    }

    private fun slotFinder() {
        sfPopup.expectedGuestsTextField.filter(InputFilter(Filter.INTEGER))

        sfPopup.earliestDateTimePicker.datePicker.settings.vetoPolicy =
            DateVetoPolicy { date -> !date.isBefore(LocalDate.now()) }

        sfPopup.earliestDateTimePicker.timePicker.settings.vetoPolicy =
            TimeVetoPolicy { time -> !time.isBefore(LocalTime.now()) }

        sfPopup.submitButton.addActionListener {
            val expectedGuests = sfPopup.expectedGuestsTextField.text.trim().toInt()
            val date = sfPopup.earliestDateTimePicker.datePicker.date
            val time = sfPopup.earliestDateTimePicker.timePicker.time
            val earliestStart = java.time.LocalDateTime.of(date, time)

            if (expectedGuests != 0 && date != null && time != null) {

                val parser = Parser(control.venues, control.events)
                val result = parser.findAvailableSlot(expectedGuests, earliestStart, ui.durationField.text.toLong())

                dialog.dispose()

            } else {
                JOptionPane.showMessageDialog(null, "Fields are incomplete")
            }
        }
        sfPopup.cancelButton.addActionListener { dialog.dispose() }
    }

    private fun eventViewer() {
        val availablePeople = mutableListOf<Person>()

        fun updateEventDetails() {
            val selectedIndex = ui.eventComboBox.selectedIndex
            if (selectedIndex == -1 || control.events.isEmpty()) return
            val select = control.events[selectedIndex]
            ui.venueLabel.text = select.venue.name
            ui.capacityLabel.text = select.venue.capacity.toString()
            ui.durationLabel.text = "${select.durationMinutes} Minutes"
            ui.attendingLabel.text = select.attendees.size.toString()
            ui.startDateLabel.text = select.startTime.toString()

            ui.participantComboBox.removeAllItems()
            availablePeople.clear()
            for (person in control.people) {
                if (person !in select.attendees) {
                    ui.participantComboBox.addItem(person.name)
                    availablePeople.add(person)
                }
            }
        }

        ui.viewEventsButton.addActionListener {
            showPanel(ui.eventViewerPanel)
            refreshEventViewerComboBox()
            updateEventDetails()
        }

        ui.eventComboBox.addActionListener {
            updateEventDetails()
        }

        ui.submitButton3.addActionListener {
            val eventIndex = ui.eventComboBox.selectedIndex
            val personIndex = ui.participantComboBox.selectedIndex
            if (eventIndex == -1 || personIndex == -1) {
                JOptionPane.showMessageDialog(null, "Select an event and an attendee")
                return@addActionListener
            }

            val select = control.events[eventIndex]
            val availablePerson = availablePeople[personIndex]

            if (select.attendees.size < select.venue.capacity) {
                select.addAttendee(availablePerson)
                ui.attendingLabel.text = select.attendees.size.toString()
                availablePeople.removeAt(personIndex)
                ui.participantComboBox.removeItemAt(personIndex)
                Persistence.writeEvents(control.events)
            } else {
                JOptionPane.showMessageDialog(null, "Event is full")
            }
        }
        ui.backButton3.addActionListener { showPanel(ui.eventAppPanel) }
    }

    private fun eventScheduler() {
        val columnNames = arrayOf("Title", "Duration", "Venue", "Start Time")
        val model = DefaultTableModel(columnNames, 0)
        ui.eventTable.model = model

        fun updateEventSchedulerDetails() {
            model.rowCount = 0
            if (control.events.isNotEmpty()) {
                for (event in control.events) {
                    val row = arrayOf(event.title, event.durationMinutes,
                        event.venue.name, event.startTime)
                    model.addRow(row)
                }
            } else {
                JOptionPane.showMessageDialog(null, "No events available")
            }
        }

        ui.eventSchedulerButton.addActionListener {
            showPanel(ui.eventSchedulerPanel)
            updateEventSchedulerDetails()
        }

        ui.scheduleButton.addActionListener {
            if (control.events.isNotEmpty()) {
                updateEventSchedulerDetails()
                JOptionPane.showMessageDialog(null, "Events have been scheduled")
            } else {
                JOptionPane.showMessageDialog(null, "No events available")
            }
        }
        ui.backButton4.addActionListener { showPanel(ui.eventAppPanel) }
    }

    fun show() {
        val frame = JFrame("Event Manager")
        frame.contentPane = ui.rootPanel
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.pack()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }

    private fun showPopup() {
        dialog.contentPane = sfPopup.contentPane
        dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
        dialog.pack()
        dialog.setLocationRelativeTo(null)
        dialog.isVisible = true }

    private fun showPanel(panel: Component) {
        ui.rootPanel.removeAll()
        ui.rootPanel.add(panel)
        ui.rootPanel.revalidate()
        ui.rootPanel.repaint()
    }

    private fun clearFields(panel: JPanel) {
        panel.components
            .filterIsInstance<JTextField>()
            .forEach { it.text = "" }
    }

    private fun refreshVenueComboBox() {
        ui.venueComboBox.removeAllItems()
        for (venue in control.venues) {
            ui.venueComboBox.addItem(venue.name)
        }
    }

    private fun refreshEventViewerComboBox() {
        ui.eventComboBox.removeAllItems()
        for (event in control.events) {
            ui.eventComboBox.addItem(event.title)
        }
    }
}
