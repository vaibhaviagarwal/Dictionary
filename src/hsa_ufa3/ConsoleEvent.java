package hsa_ufa3;

import javax.swing.*;
//import java.awt.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

/**
 * ConsoleEvent is a wrapper for AWTEvents that provides a unified interface
 * for handling mouse and keyboard events. It defines several event type constants
 * and offers methods to retrieve event-specific information.
 */
public class ConsoleEvent {
    private boolean consumed = false;

    // Event type constants.
    public static final int MOUSEPRESSED   = 0;
    public static final int MOUSERELEASED  = 1;
    public static final int MOUSECLICKED   = 2;
    public static final int MOUSEMOVED     = 3;
    public static final int MOUSEDRAGGED   = 4;
    public static final int MOUSEEXITED    = 5;
    public static final int MOUSEENTERED   = 6;
    public static final int KEYTYPED       = 7;
    public static final int KEYPRESSED     = 8;
    public static final int KEYRELEASED    = 9;
    public static final int ACTIONEVENT    = 10;
    public static final int MOUSEWHEELMOVED = 11;
    public static final int FOCUSGAINED = 12;
    public static final int FOCUSLOST = 13;


    public final int type;
    private final AWTEvent event;

    /**
     * Constructs a ConsoleEvent with the specified AWTEvent and event type.
     *
     * @param event the underlying AWTEvent; must not be null
     * @param type  the event type, defined by the constants in this class
     * @throws IllegalArgumentException if event is null
     */
    public ConsoleEvent(AWTEvent event, int type) {
        if (event == null) {
            throw new IllegalArgumentException("AWTEvent cannot be null.");
        }
        this.event = event;
        this.type = type;
    }

    /**
     * Returns the underlying AWTEvent.
     *
     * @return the underlying AWTEvent
     */
    public AWTEvent getAWTEvent() {
        return event;
    }

    /**
     * Returns the source object of the event.
     *
     * @return the source object of the event
     */
    public Object getSource() {
        return event.getSource();
    }


    /**
     * Returns the point where the mouse event occurred.
     *
     * @return the Point of the mouse event
     * @throws IllegalStateException if the underlying event is not a MouseEvent
     */
    public Point getPoint() {
        if (event instanceof MouseEvent) {
            return ((MouseEvent) event).getPoint();
        } else {
            throw new IllegalStateException("Event of type " + event.getClass().getName() +
                    " is not a MouseEvent.");
        }
    }

    public int getWheelRotation() {
        if (event instanceof MouseWheelEvent) {
            return ((MouseWheelEvent) event).getWheelRotation();
        } else {
            throw new IllegalStateException("Not a MouseWheelEvent.");
        }
    }

    /**
     * Returns the mouse button used to trigger the event.
     * Returns 1 for left, 2 for middle, and 3 for right mouse buttons.
     *
     * @return the mouse button number
     * @throws IllegalStateException if the underlying event is not a MouseEvent
     */
    public int getButton() {
        if (event instanceof MouseEvent) {
            MouseEvent me = (MouseEvent) event;
            if (SwingUtilities.isLeftMouseButton(me)) {
                return 1;
            } else if (SwingUtilities.isMiddleMouseButton(me)) {
                return 2;
            } else if (SwingUtilities.isRightMouseButton(me)) {
                return 3;
            } else {
                return me.getButton();
            }
        } else {
            throw new IllegalStateException("Event of type " + event.getClass().getName() +
                    " is not a MouseEvent.");
        }
    }

    /**
     * Returns the key code associated with the key event.
     *
     * @return the key code
     * @throws IllegalStateException if the underlying event is not a KeyEvent
     */
    public int getKeyCode() {
        if (event instanceof KeyEvent) {
            return ((KeyEvent) event).getKeyCode();
        } else {
            throw new IllegalStateException("Event of type " + event.getClass().getName() +
                    " is not a KeyEvent.");
        }
    }

    /**
     * Returns the key character associated with the key event.
     *
     * @return the key character
     * @throws IllegalStateException if the underlying event is not a KeyEvent
     */
    public char getKeyChar() {
        if (event instanceof KeyEvent) {
            return ((KeyEvent) event).getKeyChar();
        } else {
            throw new IllegalStateException("Event of type " + event.getClass().getName() +
                    " is not a KeyEvent.");
        }
    }
    private void consume() {
        this.consumed = true;
    }

    public boolean isConsumed() {
        return consumed;
    }

    public boolean isType(int expectedType) {
        if (this.type == expectedType && !consumed) {
            this.consumed = true;
            return true;
        }
        return false;
    }

    public MouseWheelEvent getMouseWheelEvent() {
        return (MouseWheelEvent) event;
    }


}
