package hsa_ufa3;

import javax.swing.*;
import java.awt.*;

import java.awt.geom.AffineTransform;

import java.io.File;
import java.io.FileNotFoundException;



/**
 * MixerText is responsible for drawing and transforming text on a custom canvas.
 * It handles loading files and drawing strings with optional margin formatting.
 *
 * <p>This class uses a Transformation object to apply affine transformations
 * to the text before drawing, and a ConsoleCanvas to obtain the graphics context
 * and font information.</p>
 *
 */

public class MixerText {

    private Transform transform;
    private ConsoleCanvas myCanvas;
    private JFrame myFrame;
    // Constants for file loading paths
    private static final String[] CONTENT_ROOTS = {"", "src/", "./", "./src/"};
    private static final String SRC_PREFIX = "scr/";  // Fallback prefix for path correction

    /**
     * Constructs a MixerText instance.
     *
     * @param canvas the ConsoleCanvas used for drawing
     * @param transform the Transformation object used for text transformations
     * @param frame the JFrame used for UI context
     */
    public MixerText(ConsoleCanvas canvas, Transform transform, JFrame frame) {
        this.myFrame = frame;
        this.myCanvas = canvas;
        this.transform = transform;
    }


    /**
     * Attempts to load a file from various content root paths.
     *
     * @param path the relative path to the file
     * @return the File object corresponding to the loaded file
     * @throws FileNotFoundException if the file cannot be found in any of the specified paths
     */
    public File load(String path) throws FileNotFoundException {
        File temp;

        // Try loading the file from each possible content root
        for (String root : CONTENT_ROOTS) {
            temp = new File(root + path);
            if (temp.exists() && temp.isFile()) {
               // logger.info("Loaded file: " + root + path);
                return temp;
            }
        }

        // If not found, try removing the fallback prefix if present
        if (path.startsWith(SRC_PREFIX)) {
            String tempPath = path.substring(SRC_PREFIX.length());
            temp = new File(tempPath);
            if (temp.exists() && temp.isFile()) {
                //logger.info("Loaded file with fallback prefix removed: " + tempPath);
                return temp;
            }
        }

        // Log the error and throw an exception if the file is still not found
        String errorMessage = "Unable to load file: " + path;
        //logger.severe(errorMessage);
        throw new FileNotFoundException(errorMessage);
    }


    /**
     * Draws a string with the applied transformation at the specified coordinates.
     * This helper method retrieves a transformed version of the string and uses the
     * canvas’ offscreen graphics context to draw the transformed text.
     *
     * @param text the text to be drawn
     * @param x the x-coordinate for drawing the text
     * @param y the y-coordinate for drawing the text
     */
    private void drawTransformedString(String text, int x, int y) {
        // Retrieve (and cache) the transformed object for the text.
        TransformedObject tObj = transform.getOrCreateTransformedObject(text);
        // Obtain the offscreen graphics context from the canvas.
        Graphics g = myCanvas.getOffscreenGraphics();
        Graphics2D g2d = (Graphics2D) g;

        // Save the current transform so it can be restored later.
        AffineTransform savedTransform = g2d.getTransform();

        // Apply the text transformation.
        g2d.transform(tObj.transform);
        // Set drawing color and font from the canvas.
        g2d.setColor(myCanvas.getForegroundColor());
        g.setFont(myCanvas.getStringFont());


        // Draw the text.
        g2d.drawString(text, x, y);
        // Restore the original transform.
        g2d.setTransform(savedTransform);
    }

    /**
     * Draws the specified text at the given coordinates using the current transformation.
     *
     * @param text the text to draw
     * @param x the x-coordinate for drawing the text
     * @param y the y-coordinate for drawing the text
     */

    public void draw(String text, int x, int y) {
        drawTransformedString(text, x, y);
    }

    private void drawString(String text, int x, int y) {

        TransformedObject tObj = transform.getOrCreateTransformedObject(text);

        Graphics g = myCanvas.getOffscreenGraphics();
        Graphics2D g2d = (Graphics2D) g;

        AffineTransform saved = g2d.getTransform();
        g2d.transform(tObj.transform);
        g2d.setColor(myCanvas.getForegroundColor());

        Font drawStringFont = myCanvas.getStringFont();

        g.setFont(drawStringFont);

        g2d.drawString(text, x, y);

        g2d.setTransform(saved);

    }

    /**
     * Draws the specified text within the given horizontal margins.
     * The text is wrapped as necessary to fit within the margin bounds.
     * If the text is null, it is replaced with the string "<null>".
     *
     * This implementation uses Java's LineBreakMeasurer to handle wrapping,
     * which accounts for word boundaries and font metrics.
     *
     * @param text the text to draw; if null, it is replaced with "<null>"
     * @param x the initial x-coordinate for drawing the text (ignored for wrapped lines)
     * @param y the initial y-coordinate for drawing the text
     * @param marginLeft the left margin boundary for text wrapping
     * @param marginRight the right margin boundary for text wrapping
     */
    public void draw(String text, int x, int y, int marginLeft, int marginRight) {
        // Adapted from old hsa code
        Font textFont = myCanvas.getStringFont();
        FontMetrics fm = myCanvas.getFontMetrics(textFont);
        int fontHeight = fm.getHeight() + fm.getLeading();

        // Convert the printing of null to a printable string.
        if (text == null) {
            text = "<null>";
        }


        int row = 0;
        // build the string, one character at a time until it does not fit in the window
        int newX = x;
        int start = 0;
        int index = start;


        while (true) {


            while (index < text.length() && newX + fm.charWidth(text.charAt(index)) < marginRight && text.charAt(index) != '\n') {
                newX = newX + fm.charWidth(text.charAt(index));
                index++;
            }

            if (start != index) {
                drawString(text.substring(start, index), x, y + row * fontHeight);
            }

            if (index == text.length()) {
                return;
            }

            if (text.charAt(index) == '\n') {
                index++;
            }
            row++;
            start = index;
            x = marginLeft;
            newX = x;

        }

    }

    public void drawCentered(String text, int centerX, int centerY) {
        Graphics g = myCanvas.getOffscreenGraphics();
        FontMetrics fm = g.getFontMetrics(myCanvas.getStringFont());
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        draw(text, centerX - textWidth / 2, centerY + textHeight / 2);
    }

    public void drawWithShadow(String text, int x, int y, Color shadowColor, int offset) {
        Graphics2D g2d = (Graphics2D) myCanvas.getOffscreenGraphics();
        Color originalColor = myCanvas.getForegroundColor();

        g2d.setColor(shadowColor);
        g2d.drawString(text, x + offset, y + offset);

        g2d.setColor(originalColor);
        g2d.drawString(text, x, y);
    }


    /**
     * Sets the font for drawing strings on the canvas.
     *
     * @param f the new Font to be used for drawing text
     */
    public void setFont(Font f) {
        myCanvas.setFont(f);
    }
}