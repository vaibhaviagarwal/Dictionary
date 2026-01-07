package hsa_ufa3;

/**
 * The Message class displays a dialog box with a message in it until the
 * user clicks the OK button.  Do not instantiate a Message from an
 * action or paint method, as the constructor does not return until
 * until the OK button is pressed (or the window is closed).
 * <p>
 * Full documentation for the classes in the hsa package available at:
 * <br>
 * http://www.holtsoft.com/java/hsa_package.html
 * <p>
 *
 * @author Tom West
 * @version 2.0 99/02/01
 */

import javax.swing.*;
import java.awt.*;

public class Message //extends CloseableDialog
{
    public static final int DEFAULT = 0;
    public static final int WARNING = 1;
    public static final int ERROR = 2;
    public static final int PLAIN = 3;
    public static final int INFO = 4;
    public static final int QUESTION = 5;

    private static Point lastLocation = null; // Stores last dialog location

    public static String showInputDialog(String message, JFrame frame, int type){
        int icon = getMessageIcon(type);
        String s = JOptionPane.showInputDialog(frame, message);
        return s;
    }

    public static int showConfirmDialog(String message, String title, JFrame frame, boolean beep) {
        if (beep) {
            beep();
        }

        int n = JOptionPane.showConfirmDialog(
                frame,
                message,
                title,
                JOptionPane.YES_NO_OPTION);
        return n;
    }


    public static void showMessageDialog(String message, String title, JFrame frame, int type, boolean beep) {
        if (beep) {
            beep();
        }
        int icon = getMessageIcon(type);

        if (type == DEFAULT) {
            JOptionPane.showMessageDialog(frame, message);
        } else {
            JOptionPane.showMessageDialog(frame, message, title, icon);
        }
    }

    public static int showOptionDialog(String message, String title, Object[] options, JFrame frame, int type) {

        int icon = getMessageIcon(type);

        JOptionPane optionPane = new JOptionPane(message, icon, JOptionPane.DEFAULT_OPTION, null, options, options[0]);

        // Create a custom dialog
        JDialog dialog = optionPane.createDialog(frame, title);

        // If we have a last location, use it
        if (lastLocation != null) {
            dialog.setLocation(lastLocation);
        } else {
            dialog.setLocationRelativeTo(frame); // Default center relative to parent
        }

       // dialog.setModal(false);
        // Show dialog (blocking call)
        dialog.setVisible(true);

        // ✅ Store last location AFTER dialog is closed
        lastLocation = dialog.getLocation();

        // Get selected option
        Object selectedValue = optionPane.getValue();

        // If user closes the dialog, return -1
        if (selectedValue == null) return -1;

        // Find the index of the selected option
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(selectedValue)) {
                return i; // Return selected option index
            }
        }

        return -1; // No valid selection made


    }

    public static int getMessageIcon(int type) {
        int icon;

        if (type == WARNING) {
            icon = JOptionPane.WARNING_MESSAGE;
        } else if (type == ERROR) {
            icon = JOptionPane.ERROR_MESSAGE;
        } else if (type == INFO) {
            icon = JOptionPane.INFORMATION_MESSAGE;
        } else if (type == QUESTION) {
            icon = JOptionPane.QUESTION_MESSAGE;
        } else {
            icon = JOptionPane.PLAIN_MESSAGE;
        }
        return icon;
    }

    /**
     * Causes the speaker to beep.
     */
    public static void beep() {
        Toolkit.getDefaultToolkit().beep();
    } // beep (void)

}