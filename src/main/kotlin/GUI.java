import com.github.lgooddatepicker.components.DateTimePicker;

import javax.swing.*;

public class GUI {
    private JPanel SelectionPane;
    private JButton createEventButton;
    private JButton viewEventsButton;
    private JTextField emailField;
    private JTextField nameField;
    private JTextField phoneField;
    private JButton registerVenueButton;
    private JButton backButton;
    private JButton submitButton;
    private JPanel Register_Participants;
    private JPanel Event_App;
    private JButton registerParticipantsButton;
    private JPanel Register_Venue;
    private JTextField venueNameField;
    private JTextField locationField;
    private JTextField capacityField;
    private JButton backButton1;
    private JButton submitButton1;
    private JLabel Event_Application;
    private JPanel Create_Event;
    private JTextField eventTitleField;
    private JComboBox venueComboBox;
    private JButton backButton2;
    private JButton submitButton2;
    private JComboBox eventComboBox;
    private JPanel Event_Viewer;
    private JTextField durationField;
    private DateTimePicker eventDateTimePicker;
    private JComboBox participantComboBox;
    private JButton backButton3;
    private JButton submitButton3;
    private JLabel venueLabel;
    private JLabel capacityLabel;
    private JLabel startDateLabel;
    private JLabel attendingLabel;
    private JButton slotFinderButton;
    private JButton eventSchedulerButton;
    private JLabel durationLabel;
    private JLabel eventCapacityLabel;
    private JPanel Event_Scheduler;
    private JLabel eventSchedulerLabel;
    private JTable eventTable;
    private JButton backButton4;
    private JButton scheduleButton;

    public JPanel getRootPanel() { return SelectionPane; }

    public JButton getCreateEventButton() { return createEventButton; }
    public JButton getViewEventsButton() { return viewEventsButton; }
    public JButton getRegisterVenueButton() { return registerVenueButton; }
    public JButton getRegisterParticipantsButton() { return registerParticipantsButton; }
    public JButton getEventSchedulerButton() { return eventSchedulerButton; }
    public JButton getSlotFinderButton() { return slotFinderButton; }
    public JButton getBackButton() { return backButton; }
    public JButton getBackButton1() { return backButton1; }
    public JButton getBackButton2() { return backButton2; }
    public JButton getBackButton3() { return backButton3; }
    public JButton getBackButton4() { return backButton4; }
    public JButton getSubmitButton() { return submitButton; }
    public JButton getSubmitButton1() { return submitButton1; }
    public JButton getSubmitButton2() { return submitButton2; }
    public JButton getSubmitButton3() { return submitButton3; }
    public JButton getScheduleButton() { return scheduleButton; }

    public JTextField getEmailField() { return emailField; }
    public JTextField getNameField() { return nameField; }
    public JTextField getPhoneField() { return phoneField; }

    public JPanel getRegisterParticipantsPanel() { return Register_Participants; }
    public JPanel getEventAppPanel() { return Event_App; }
    public JPanel getCreateEventPanel() { return Create_Event; }
    public JPanel getRegisterVenuePanel() { return Register_Venue; }
    public JPanel getEventViewerPanel() { return Event_Viewer; }
    public JPanel getEventSchedulerPanel() { return Event_Scheduler; }

    public JTextField getVenueNameField() { return venueNameField; }
    public JTextField getLocationField() { return locationField; }
    public JTextField getCapacityField() { return capacityField; }

    public JTextField getEventTitleField() { return eventTitleField; }
    public JTextField getDurationField() { return durationField;}

    public JComboBox getVenueComboBox() { return venueComboBox; }
    public JComboBox getEventComboBox() { return eventComboBox; }
    public JComboBox getParticipantComboBox() { return participantComboBox; }

    public DateTimePicker getEventDateTimePicker() { return eventDateTimePicker; }

    public JLabel getVenueLabel() { return venueLabel; }
    public JLabel getCapacityLabel() { return capacityLabel; }
    public JLabel getDurationLabel() { return durationLabel; }
    public JLabel getStartDateLabel() { return startDateLabel; }
    public JLabel getAttendingLabel() { return attendingLabel; }
    public JLabel getEventCapacityLabel() { return eventCapacityLabel; }

    public JTable getEventTable() { return eventTable; }

}


