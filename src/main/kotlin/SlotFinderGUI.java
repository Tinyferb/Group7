import com.github.lgooddatepicker.components.DateTimePicker;

import javax.swing.*;

public class SlotFinderGUI extends JDialog {
    private JPanel SlotFinderPane;
    private JButton submitButton;
    private JButton cancelButton;
    private JTextField expectedGuestsTextField;
    private DateTimePicker earliestDateTimePicker;

    public JPanel getContentPane() { return SlotFinderPane; }
    public JButton getSubmitButton() { return submitButton; }
    public JButton getCancelButton() { return cancelButton; }
    public JTextField getExpectedGuestsTextField() { return expectedGuestsTextField; }
    public DateTimePicker getEarliestDateTimePicker() { return earliestDateTimePicker; }

}