package hsa_ufa3;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * MixerComponent provides utility methods for creating and adding Swing components
 * (such as buttons, labels, text fields, and text areas) to a custom canvas.
 *
 * All component additions are handled on the Event Dispatch Thread for reliability.
 */
public class MixerComponent {

    private final ConsoleCanvas myCanvas;

    /**
     * Constructs a MixerComponent with the specified canvas.
     *
     * @param canvas the canvas where components will be added; must not be null
     * @throws IllegalArgumentException if canvas is null
     */
    public MixerComponent(ConsoleCanvas canvas) {
        if (canvas == null) {
            throw new IllegalArgumentException("Canvas must not be null.");
        }
        this.myCanvas = canvas;
    }

    /**
     * Adds a JButton with the given label and bounds to the canvas.
     * @param label  the button text
     * @param x      the x-coordinate for the button
     * @param y      the y-coordinate for the button
     * @param width  the button width
     * @param height the button height
     * @return the created JButton
     */
    public JButton addJButton(String label, int x, int y, int width, int height) {
        JButton myButton = new JButton(label);
        myButton.setBounds(x, y, width, height);
        SwingUtilities.invokeLater(() -> {
            myCanvas.addJButton(myButton);
            myCanvas.revalidate();
            myCanvas.repaint();
        });
        return myButton;
    }

    /**
     * Adds a JLabel with the specified text and bounds to the canvas.
     * @param text   the label text
     * @param x      the x-coordinate for the label
     * @param y      the y-coordinate for the label
     * @param width  the label width
     * @param height the label height
     * @return the created JLabel
     */
    public JLabel addJLabel(String text, int x, int y, int width, int height) {
        JLabel myLabel = new JLabel(text);
        myLabel.setBounds(x, y, width, height);
        SwingUtilities.invokeLater(() -> {
            myCanvas.addJLabel(myLabel);
            myCanvas.revalidate();
            myCanvas.repaint();
        });
        return myLabel;
    }

    /**
     * Adds a JPasswordField with the specified bounds to the canvas.
     * @param x      the x-coordinate for the field
     * @param y      the y-coordinate for the field
     * @param width  the field width
     * @param height the field height
     * @return the created JPasswordField
     */
    public JPasswordField addJPasswordField(int x, int y, int width, int height) {
        JPasswordField myJPasswordField = new JPasswordField();
        myJPasswordField.setBounds(x, y, width, height);
        myJPasswordField.setBorder(createCompoundBorder());
        SwingUtilities.invokeLater(() -> {
            myCanvas.addJPasswordField(myJPasswordField);
            myCanvas.revalidate();
            myCanvas.repaint();
        });
        return myJPasswordField;
    }

    /**
     * Adds a JTextField with the specified bounds to the canvas.
     * @param x      the x-coordinate for the field
     * @param y      the y-coordinate for the field
     * @param width  the field width
     * @param height the field height
     * @return the created JTextField
     */
    public JTextField addJTextField(int x, int y, int width, int height) {
        JTextField myJTextField = new JTextField();
        myJTextField.setBounds(x, y, width, height);
        myJTextField.setBorder(createCompoundBorder());
        SwingUtilities.invokeLater(() -> {
            myCanvas.addJTextField(myJTextField);
            myCanvas.revalidate();
            myCanvas.repaint();
        });
        return myJTextField;
    }

    /**
     * Adds a JTextField with placeholder text. The placeholder is shown in gray and italicized
     * until the user focuses and begins editing the field.
     * @param x           the x-coordinate for the field
     * @param y           the y-coordinate for the field
     * @param width       the field width
     * @param height      the field height
     * @param placeholder the placeholder text
     * @return the created JTextField
     */
    public JTextField addJTextFieldWithPlaceholder(int x, int y, int width, int height, String placeholder) {
        Font italicFont = new Font("SansSerif", Font.ITALIC, 14);
        Font normalFont = new Font("SansSerif", Font.PLAIN, 14);

        JTextField textField = new JTextField(placeholder);
        textField.setBounds(x, y, width, height);
        textField.setBorder(createCompoundBorder());
        textField.setFont(italicFont);
        textField.setForeground(Color.GRAY);

        textField.addFocusListener(new java.awt.event.FocusListener() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setFont(normalFont);
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setFont(italicFont);
                    textField.setForeground(Color.GRAY);
                }
            }
        });

        SwingUtilities.invokeLater(() -> {
            myCanvas.addJTextField(textField);
            myCanvas.revalidate();
            myCanvas.repaint();
        });
        return textField;
    }

    /**
     * Adds a JTextArea wrapped in a JScrollPane with the specified bounds to the canvas.
     * The text area is set to wrap lines and is editable.
     * @param x      the x-coordinate for the text area
     * @param y      the y-coordinate for the text area
     * @param width  the width of the scroll pane
     * @param height the height of the scroll pane
     * @return the created JTextArea
     */
    public JTextArea addJTextArea(int x, int y, int width, int height) {
        JTextArea myJTextArea = new JTextArea();
        myJTextArea.setLineWrap(true);
        myJTextArea.setWrapStyleWord(true);
        myJTextArea.setEditable(true);
        myJTextArea.setBorder(createCompoundBorder());

        JScrollPane scrollPane = new JScrollPane(myJTextArea);
        scrollPane.setBounds(x, y, width, height);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        SwingUtilities.invokeLater(() -> {
            myCanvas.add(scrollPane);
            myCanvas.revalidate();
            myCanvas.repaint();
        });

        return myJTextArea;
    }

    /**
     * Adds a JTextPane wrapped in a JScrollPane with the specified bounds to the canvas.
     * @param x      the x-coordinate for the text pane
     * @param y      the y-coordinate for the text pane
     * @param width  the width of the scroll pane
     * @param height the height of the scroll pane
     * @return the created JTextPane
     */
    public JTextPane addJTextPane(int x, int y, int width, int height) {
        JTextPane textPane = new JTextPane();
        textPane.setEditable(true);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBounds(x, y, width, height);

        SwingUtilities.invokeLater(() -> {
            myCanvas.add(scrollPane);
            myCanvas.revalidate();
            myCanvas.repaint();
        });

        return textPane;
    }

    /**
     * Creates a compound border combining a black line border and an empty margin.
     * @return a Border to be applied to components for consistent styling
     */
    private Border createCompoundBorder() {
        Border lineBorder = BorderFactory.createLineBorder(Color.BLACK);
        return BorderFactory.createCompoundBorder(lineBorder,
                BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }


}
