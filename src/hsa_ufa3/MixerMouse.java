package hsa_ufa3;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * MixerMouse provides a utility to retrieve the current mouse pointer position relative to a given canvas.
 * It converts the mouse's screen coordinates to the coordinate space of the provided canvas.
 */
public class MixerMouse {

    private final ConsoleCanvas myCanvas;
    private static final Logger logger = Logger.getLogger(MixerMouse.class.getName());

    /**
     * Constructs a MixerMouse instance with the specified canvas.
     *
     * @param canvas the canvas on which the mouse position will be calculated; must not be null
     * @throws IllegalArgumentException if the provided canvas is null
     */
    public MixerMouse(ConsoleCanvas canvas) {
        if (canvas == null) {
            throw new IllegalArgumentException("Canvas must not be null.");
        }
        this.myCanvas = canvas;
    }

    /**
     * Retrieves the current position of the mouse pointer relative to the canvas.
     * If the pointer information is unavailable or the canvas is not showing,
     * an empty Optional is returned.
     *
     * @return an Optional containing a {@link Point} representing the mouse position in the canvas coordinate space,
     *         or Optional.empty() if the pointer information is unavailable.
     */
    public Point getPosition() {
        if (!myCanvas.isShowing()) {
            logger.warning("Canvas is not visible; mouse position may not be accurate.");
        }
        PointerInfo pointerInfo = MouseInfo.getPointerInfo();
        if (pointerInfo == null) {
            logger.warning("Mouse pointer information is unavailable.");
            return null;
        }
        Point p = pointerInfo.getLocation();
        SwingUtilities.convertPointFromScreen(p, myCanvas);
        // Return a defensive copy.
        return p;
    }
}
