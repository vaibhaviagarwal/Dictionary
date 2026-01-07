package hsa_ufa3;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * ConsoleCanvas is a Swing-based re-implementation of the old HSA Console.
 * It serves as the primary drawing surface and handles graphics output,
 * keyboard and mouse input, and timer events. Adapted from legacy HSA code.
 * <p>
 * Notable updates include improved synchronization, modernized input/output routines,
 * and enhanced method documentation.
 * </p>
 *
 * @author Sam Scott
 * @author Tom West
 * @author Don Corea - Updated and refactored version
 */
public class ConsoleCanvas extends JPanel
        implements ActionListener, KeyListener, MouseListener,
        MouseMotionListener, MouseWheelListener, FocusListener {

    // ****************************
    // ***** Instance Variables
    // ****************************

    /**
     * Window title.
     */
    private String title;
    /**
     * Reference to the parent Console.
     */
    private final Console container;

    // Screen variables
    private final BufferedImage buffer;
    private Color foregroundColor = Color.black;
    private Color backgroundColor = Color.white;
    private final int width, height;
    private boolean xorMode = false;
    private Color xorColor = backgroundColor;
    private Font drawStringFont;

    // Text input/output variables
    private Font textFont;
    private int fontHeight, fontBase, fontWidth;
    private int cursorRow = 0, cursorCol = 0;
    private boolean cursorFlashing = false;
    private int flashSpeed = 20; // in frames
    private int flashCount = 0;
    private boolean cursorVisible = false;

    // Text output layout variables
    private static final int MARGIN = 3;
    private int currentRow = 0, currentCol = 0;
    private int actualRow = 0, actualCol = 0;
    private int startCol = 0, startRow = 0;
    private int maxRow = 0, maxCol = 0;
    private static final int TAB_SIZE = 8;

    // Keyboard Buffer & Input Variables
    private static final int BUFFER_SIZE = 2048;
    private static final int EMPTY_BUFFER = -1;
    private final char[] kbdBuffer = new char[BUFFER_SIZE];
    private int kbdBufferHead = 0, kbdBufferTail = 0;
    private final char[] lineBuffer = new char[BUFFER_SIZE];
    private int lineBufferHead = 0, lineBufferTail = 0;
    protected int ungotChar = EMPTY_BUFFER;
    private boolean echoOn = true;

    // List of keys currently pressed
    private final ArrayList<Integer> keysDown = new ArrayList<>();

    private final List<Consumer<ConsoleEvent>> mouseHandlers = new ArrayList<>();
    private final List<Consumer<ConsoleEvent>> actionHandlers = new ArrayList<>();
    private final List<Consumer<KeyEvent>> keyPressedHandlers = new ArrayList<>();
    private final List<Consumer<KeyEvent>> keyReleasedHandlers = new ArrayList<>();
    private final List<Consumer<KeyEvent>> keyTypedHandlers = new ArrayList<>();


    private ArrayList<Timer> timers;
    private ArrayList<Integer> timerValues;
    private Timer timer;
    // Event list (synchronized for thread safety)
    private final List<ConsoleEvent> events = Collections.synchronizedList(new ArrayList<>());

    // Anti-aliasing flag
    boolean antiAlias;
    int strokeWidth;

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

    /**
     * Executes a drawing action using a Graphics2D context.
     * This method centralizes obtaining, configuring (including anti-aliasing),
     * and disposing of the graphics context.
     *
     * @param action a Consumer that performs drawing operations
     */
    private void withGraphics(Consumer<Graphics2D> action) {


        Graphics2D g2d = (Graphics2D) buffer.getGraphics();
        if (antiAlias) {


            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        }
        if (xorMode) {
            g2d.setXORMode(xorColor);

        } else {
            g2d.setPaintMode();
        }
        try {
            action.accept(g2d);
        } finally {
            g2d.dispose();
        }
    }

    // ****************************
    // ***** Event Management Methods
    // ****************************

    /**
     * Clears all stored ConsoleEvents.
     */
    public void clearEvents() {
        events.clear();
    }

    /**
     * Returns an array of currently stored ConsoleEvents.
     *
     * @return an array of ConsoleEvent
     */
    public List<ConsoleEvent> getEvents() {
        synchronized (events) {
            return events;
        }
    }
    // ****************************
    // ***** Constructor
    // ****************************

    /**
     * Constructs a ConsoleCanvas with specified dimensions, font size, title, and associated Console.
     *
     * @param width    the canvas width in pixels
     * @param height   the canvas height in pixels
     * @param fontSize the default font size for text output
     * @param title    the title of the console
     * @param console  the associated Console object
     */
    public ConsoleCanvas(int width, int height, int fontSize, String title, Console console) {
        timers = new ArrayList<Timer>();
        timerValues = new ArrayList<Integer>();

        this.container = console;
        this.title = title;
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        this.width = width;
        this.height = height;
        buffer = new BufferedImage(width, height, BufferedImage.TYPE_4BYTE_ABGR);

        // Setup text properties.
        textFont = new Font("monospaced", Font.PLAIN, fontSize);
        FontMetrics fm = getFontMetrics(textFont);
        fontHeight = fm.getHeight() + fm.getLeading();
        fontBase = fm.getDescent();
        fontWidth = 0;
        for (int ch = 32; ch < 127; ch++) {
            fontWidth = Math.max(fontWidth, fm.charWidth(ch));
        }

        // Determine maximum rows and columns.
        maxCol = (width - 2 * MARGIN) / fontWidth - 1;
        maxRow = (height - 2 * MARGIN) / fontHeight - 1;

        clear();
        timer = new Timer(15, this);
        timer.start();
        setFocusable(true);
        requestFocusInWindow();
    }

    // ****************************
    // ***** Graphics Methods
    // ****************************

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public Color getForegroundColor() {
        return foregroundColor;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    /**
     * Clears the entire offscreen buffer with the background color and resets the cursor.
     */
    protected void clear() {
        withGraphics(g2d -> {
            g2d.setColor(backgroundColor);
            g2d.fillRect(0, 0, width, height);
        });
        setCursor(0, 0);
    }

    /**
     * Clears a rectangular region on the offscreen buffer.
     *
     * @param x      the x-coordinate of the rectangle
     * @param y      the y-coordinate of the rectangle
     * @param width  the rectangle width
     * @param height the rectangle height
     */
    protected void clearRect(int x, int y, int width, int height) {
        withGraphics(g2d -> {
            g2d.setColor(backgroundColor);
            g2d.fillRect(x + MARGIN, y + MARGIN, width, height);
        });
    }

    /**
     * Copies a rectangular area from the buffer to another location.
     *
     * @param x      the source x-coordinate
     * @param y      the source y-coordinate
     * @param width  the width of the area to copy
     * @param height the height of the area to copy
     * @param dx     the horizontal offset for the copy
     * @param dy     the vertical offset for the copy
     */
    protected void copyArea(int x, int y, int width, int height, int dx, int dy) {
        withGraphics(g2d -> {
            g2d.copyArea(x, y, width, height, dx, dy);
        });
    }


    protected void setPaintMode() {
        xorMode = false;
    }

    protected void setXORMode(Color c) {
        xorMode = true;
        xorColor = c;
    }

    protected void drawRect(int x, int y, int width, int height) {
        withGraphics(g2d -> {
            g2d.setColor(foregroundColor);
            g2d.drawRect(x, y, width, height);
        });
    }

    /**
     * Returns the font used for drawing strings.
     *
     * @return the draw string font
     */
    public Font getStringFont() {
        return drawStringFont;
    }

    /**
     * Sets the cursor position for text output.
     *
     * @param row the row index
     * @param col the column index
     */
    public void setCursor(int row, int col) {
        if (cursorFlashing) {
            cursorOff();
        }
        currentRow = row;
        currentCol = col;
        actualRow = row;
        actualCol = col;
        if (cursorFlashing) {
            cursorOn();
        }
    }

    /**
     * Returns the current cursor column.
     *
     * @return the current column index
     */
    public int getCurrentColumn() {
        return cursorCol;
    }

    /**
     * Returns the current cursor row.
     *
     * @return the current row index
     */
    public int getCurrentRow() {
        return cursorRow;
    }

    /**
     * Returns the total number of columns available.
     *
     * @return the number of columns
     */
    public int getNumColumns() {
        return maxCol + 1;
    }

    /**
     * Returns the total number of rows available.
     *
     * @return the number of rows
     */
    public int getNumRows() {
        return maxRow + 1;
    }

    /**
     * Sets the internal cursor position.
     *
     * @param row the row index
     * @param col the column index
     */
    private void setCursorPos(int row, int col) {
        if (cursorFlashing) {
            cursorOff();
        }
        cursorRow = row;
        cursorCol = col;
        if (cursorFlashing) {
            cursorOn();
        }
    }


    /**
     * Writes the given text to the offscreen buffer at the current cursor position.
     * Handles newline and tab characters and updates cursor positions accordingly.
     *
     * @param text the text to print
     */
    public void print(String text) {
        if (text == null) {
            text = "<null>";
        }

        int len = text.length();
        int start = 0;
        int index;

        while (true) {
            index = start;
            if (index == len) {
                setCursorPos(actualRow, actualCol);
                return;
            }
            // Process characters until newline, tab, or maximum column reached
            while (index < len && text.charAt(index) != '\n' && text.charAt(index) != '\t'
                    && (index - start < maxCol - currentCol)) {
                index++;
            }
            if (start != index) {
                drawText(currentRow, currentCol, text.substring(start, index));
                currentCol += index - start;
                actualCol = currentCol;
            }
            if (index == len) {
                setCursorPos(actualRow, actualCol);
                return;
            }
            char ch = text.charAt(index);
            if (ch == '\n') {
                clearToEOL(currentRow, currentCol);
                processNewLine();
            } else if (ch == '\t') {
                processTab();
            } else {
                if (currentCol <= maxCol) {
                    drawText(currentRow, currentCol, text.substring(index, index + 1));
                    if (currentCol < maxCol) {
                        currentCol++;
                        actualCol = currentCol;
                    } else {
                        processLineWrap();
                    }
                } else {
                    processLineWrap();
                    drawText(currentRow, 1, text.substring(index, index + 1));
                    currentCol = 0;
                    actualCol = currentCol;
                    actualRow = currentRow;
                    index--; // adjustment
                }
            }
            start = index + 1;
        }
    }

    /**
     * Helper method to handle newline processing.
     */
    private void processNewLine() {
        if (currentRow < maxRow) {
            currentRow++;
            currentCol = 0;
            actualRow = currentRow;
            actualCol = currentCol;
        } else {
            scrollUpALine();
            startRow--;
            currentCol = 0;
            actualCol = currentCol;
        }
    }

    /**
     * Helper method to process tab characters.
     */
    private void processTab() {
        int numSpaces = TAB_SIZE - ((currentCol - 1) % TAB_SIZE);
        if (currentCol + numSpaces > maxCol) {
            print("\n");
        } else {
            print("        ".substring(0, numSpaces));
        }
    }

    /**
     * Helper method to process line wrapping.
     */
    private void processLineWrap() {
        if (currentRow < maxRow) {
            currentCol = 0;
            actualCol = 0;
            currentRow++;
            actualRow = currentRow;
        } else {
            scrollUpALine();
            startRow--;
        }
    }

    /**
     * Draws text at the specified row and column on the offscreen buffer.
     *
     * @param row  the row index
     * @param col  the column index
     * @param text the text to draw
     */
    private void drawText(int row, int col, String text) {
        int x = col * fontWidth;
        int y = row * fontHeight;
        withGraphics(g2d -> {
            // Clear the area where text will be drawn.
            g2d.setColor(backgroundColor);
            g2d.fillRect(x + MARGIN, y + MARGIN, fontWidth * text.length(), fontHeight);
            // Draw the text.
            g2d.setColor(foregroundColor);
            g2d.setFont(textFont);
            g2d.drawString(text, x + MARGIN, y + MARGIN + fontHeight - fontBase);
        });
    }

    /**
     * Clears from the specified column to the end of the line.
     *
     * @param row the row index
     * @param col the starting column index
     */
    private void clearToEOL(int row, int col) {
        int x = col * fontWidth;
        int y = row * fontHeight;
        int len = width - x;
        withGraphics(g2d -> {
            g2d.setColor(backgroundColor);
            g2d.fillRect(x + MARGIN, y + MARGIN, len, fontHeight);
        });
    }

    /**
     * Scrolls the offscreen buffer up by one line.
     */
    private void scrollUpALine() {
        synchronized (container) {
            withGraphics(g2d -> {
                g2d.copyArea(0, fontHeight, width, height - fontHeight, 0, -fontHeight);
                g2d.setColor(backgroundColor);
                g2d.fillRect(0, height - fontHeight, width, fontHeight);
            });
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        synchronized (container) {
            g.drawImage(buffer, 0, 0, width, height, null);
        }
    }

    // ****************************
    // ***** Input Methods
    // ****************************

    /**
     * Retrieves the next character from the keyboard buffer.
     * Waits if necessary until input is available.
     *
     * @param cursor whether to display the cursor during waiting
     * @return the next character
     */
    public synchronized char getChar(boolean cursor) {
        while (kbdBufferHead == kbdBufferTail) {
            try {
                container.setTitle(title + " - Waiting for input");
                if (cursor) {
                    cursorOn();
                } else {
                    cursorOff();
                }
                wait();
                if (cursor) {
                    cursorOff();
                }
                container.setTitle(title + " - Running");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        char ch = kbdBuffer[kbdBufferTail];
        kbdBufferTail = (kbdBufferTail + 1) % kbdBuffer.length;
        return ch;
    }

    /**
     * Reads a single character from the Console, discarding extra whitespace.
     *
     * @return the character read
     */
    public synchronized char readChar() {
        char result;
        char ch;
        if (ungotChar != EMPTY_BUFFER) {
            result = (char) ungotChar;
            ungotChar = EMPTY_BUFFER;
            return result;
        }
        if (lineBufferHead != lineBufferTail) {
            result = lineBuffer[lineBufferTail];
            lineBufferTail = (lineBufferTail + 1) % lineBuffer.length;
            return result;
        }
        startRow = currentRow;
        startCol = currentCol;
        if (currentRow > maxRow) {
            startRow++;
            currentCol = 0;
        }
        while (true) {
            ch = getChar(true);
            if (ch == '\n') {
                if (echoOn) {
                    print("\n");
                }
                lineBuffer[lineBufferHead] = '\n';
                lineBufferHead = (lineBufferHead + 1) % lineBuffer.length;
                break;
            }
            if (ch == '\b') {
                if (lineBufferHead == lineBufferTail) {
                    System.err.println("Backspace received with empty line buffer.");
                } else {
                    lineBufferHead = (lineBufferHead + lineBuffer.length - 1) % lineBuffer.length;
                    if (echoOn) {
                        if (lineBuffer[lineBufferHead] != '\t') {
                            erasePreviousChar();
                        } else {
                            eraseLineOfInput();
                            int cnt = lineBufferTail;
                            while (cnt != lineBufferHead) {
                                container.print(String.valueOf(lineBuffer[cnt]));
                                cnt = (cnt + 1) % lineBuffer.length;
                            }
                        }
                    }
                }
            } else if (ch == '\025') { // Ctrl+U to erase line
                if (echoOn) {
                    eraseLineOfInput();
                }
                lineBufferHead = lineBufferTail;
            } else {
                if (echoOn) {
                    container.print(String.valueOf(ch));
                }
                lineBuffer[lineBufferHead] = ch;
                lineBufferHead = (lineBufferHead + 1) % lineBuffer.length;
            }
        }
        result = lineBuffer[lineBufferTail];
        lineBufferTail = (lineBufferTail + 1) % lineBuffer.length;
        return result;
    }

    /**
     * Returns true if the specified key (by key code) is currently pressed.
     *
     * @param key the key code
     * @return true if pressed, false otherwise
     */
    public boolean isKeyDown(int key) {
        return keysDown.contains(key);
    }

    /**
     * Returns an array of key codes for currently pressed keys.
     *
     * @return an array of key codes
     */
    public int[] getKeysDown() {
        int[] intArray = new int[keysDown.size()];
        for (int i = 0; i < keysDown.size(); i++) {
            intArray[i] = keysDown.get(i);
        }
        return intArray;
    }

    // ****************************
    // ***** Timer and Utility Methods
    // ****************************

    /**
     * Stops the canvas refresh timer.
     */
    public void stopTimer() {
        timer.stop();
    }

    // ****************************
    // ***** Component Addition Methods
    // ****************************

    /**
     * Adds a JTextField to the canvas.
     *
     * @param myJTextField the JTextField to add
     */
    public void addJTextField(JTextField myJTextField) {
        add(myJTextField);
        myJTextField.addActionListener(this);

        // Ensure canvas regains focus after the button is clicked
        myJTextField.addActionListener(e -> {
            // Request focus on the canvas *after* the event has processed
            SwingUtilities.invokeLater(() -> {
                this.requestFocusInWindow();
            });
        });

    }

    /**
     * Adds a JPasswordField to the canvas.
     *
     * @param myJPasswordField the JPasswordField to add
     */
    public void addJPasswordField(JPasswordField myJPasswordField) {
        add(myJPasswordField);
        myJPasswordField.addActionListener(this);
    }

    /**
     * Adds a JTextArea to the canvas.
     *
     * @param myJTextArea the JTextArea to add
     */
    public void addJTextArea(JTextArea myJTextArea) {
        add(myJTextArea);
    }

    /**
     * Adds a JButton to the canvas.
     *
     * @param myButton the JButton to add
     */
    public void addJButton(JButton myButton) {
        myButton.setRequestFocusEnabled(false);
        add(myButton);
        myButton.addActionListener(this);
        // Ensure canvas regains focus after the button is clicked
        myButton.addActionListener(e -> {
            // Request focus on the canvas *after* the event has processed
            SwingUtilities.invokeLater(() -> {
                this.requestFocusInWindow();
            });
        });
    }

    /**
     * Adds a JLabel to the canvas.
     *
     * @param myLabel the JLabel to add
     */
    public void addJLabel(JLabel myLabel) {
        add(myLabel);
    }

    /**
     * Adds a Timer with the specified interval.
     *
     * @param interval the timer interval in milliseconds
     * @return the created Timer
     */
    public Timer addTimer(int interval) {
        // add myButton to arraylist of timers
        Timer myTimer = new Timer(interval, this);
        timers.add(myTimer);
        timerValues.add(0);
        return myTimer;
    }


    /**
     * Returns the current value of the specified Timer.
     *
     * @param myTimer the Timer to query
     * @return the timer value
     */
    public int getTimerValue(Timer myTimer) {
        int index = timers.indexOf(myTimer);
        //System.out.println(myTimer + " was found at location " + index);
        if (index >= 0) {
            //System.out.println("We have the values " + timerValues);
            return timerValues.get(index);
        } else {
            //System.out.println("Unable to locate timer");
            return 0;
        }
    }


    /**
     * Resets the timer value for the specified Timer.
     *
     * @param myTimer the Timer to reset
     * @return true if reset successfully, false otherwise
     */
    public boolean resetTimerValue(Timer myTimer) {

        for (int i = 0; i < timers.size(); i++) {
            if (myTimer == timers.get(i)) {
                //update the value of the timer
                timerValues.set(i, 0);
                return true;
            }
        }
        return false;
    }

    // ****************************
    // ***** Cursor and Screen Methods
    // ****************************

    private void cursorOff() {
        synchronized (container) {
            cursorFlashing = false;
            if (cursorVisible) {
                toggleVisibleCursor();
            }
        }
    }

    private void cursorOn() {
        synchronized (container) {
            cursorFlashing = true;
        }
    }

    private void toggleVisibleCursor() {
        if (xorMode) {
            drawRect(actualCol * fontWidth + MARGIN, actualRow * fontHeight + MARGIN, fontWidth, fontHeight);
        } else {
            setXORMode(backgroundColor);
            drawRect(actualCol * fontWidth + MARGIN, actualRow * fontHeight + MARGIN, fontWidth, fontHeight);
            setPaintMode();
        }
        cursorVisible = !cursorVisible;
    }

    /**
     * Erases the previous character in the input line.
     */
    private void erasePreviousChar() {
        if (currentCol > 0) {
            currentCol--;
        } else if (currentRow > 0) {
            currentRow--;
            currentCol = maxCol;
        }
        actualRow = currentRow;
        actualCol = currentCol;
        drawText(currentRow, currentCol, " ");
        setCursorPos(currentRow, currentCol);
        if (currentCol == -1 && currentRow != startRow) {
            currentCol = maxCol + 1;
            currentRow--;
        }
    }

    /**
     * Erases the entire current input line.
     */
    private void eraseLineOfInput() {
        int numChars = (actualCol - startCol) + maxCol * (actualRow - startRow);
        currentRow = startRow;
        currentCol = startCol;
        actualRow = startRow;
        actualCol = startCol;
        for (int cnt = 0; cnt < numChars; cnt++) {
            print(" ");
        }
        currentRow = startRow;
        currentCol = startCol;
        actualRow = startRow;
        actualCol = startCol;
        setCursorPos(currentRow, currentCol);
    }


    public Graphics getOffscreenGraphics() {
        Graphics g = buffer.getGraphics();
        if (xorMode) {
            g.setXORMode(xorColor);
        } else {
            g.setPaintMode();
        }
        return g;
    }


    // ****************************
    // ***** Helper Methods
    // ****************************

    public void setColor(Color myColor) {
        this.foregroundColor = myColor;
    }

    public void setBackgroundColor(Color myColor) {
        this.backgroundColor = myColor;
    }

    public void setStrokeWidth(int stroke) {
        this.strokeWidth = stroke;
    } // add strokeWidth field

    public void setFont(Font font) {
        this.drawStringFont = font;
    }
    public void setAntiAliasing(boolean aa) {
        this.antiAlias = aa;
    }
    // ****************************
    // ***** MouseListener and MouseMotionListener Methods
    // ****************************
    @Override
    public void mousePressed(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEPRESSED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSERELEASED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSECLICKED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEMOVED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEDRAGGED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEEXITED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEENTERED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.MOUSEWHEELMOVED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }
    // ****************************
    // ***** KeyListener Methods
    // ****************************

    @Override
    public void keyPressed(KeyEvent e) {
        events.add(new ConsoleEvent(e, KEYPRESSED));
        if (!keysDown.contains(e.getKeyCode())) {
            keysDown.add(e.getKeyCode());
        }
        // Call all registered handlers
        for (Consumer<KeyEvent> handler : keyPressedHandlers) handler.accept(e);

        // --- Existing buffer logic below ---
        char ch = e.getKeyChar();
        if ((ch >= ' ' && ch <= '~') || ch == '\b' || ch == '\t' || ch == '\n' || ch == '\025') {
            kbdBuffer[kbdBufferHead] = ch;
            kbdBufferHead = (kbdBufferHead + 1) % kbdBuffer.length;
            synchronized (this) {
                notifyAll();
            }
        } else if (ch == '\026') {
            Transferable clipData = getToolkit().getSystemClipboard().getContents(this);
            try {
                String s = (String) clipData.getTransferData(DataFlavor.stringFlavor);
                int bufferUsed = (kbdBufferHead - kbdBufferTail + kbdBuffer.length) % kbdBuffer.length;
                if (s.length() > kbdBuffer.length - bufferUsed) {
                    System.err.println("Paste data too large for buffer.");
                } else {
                    for (int cnt = 0; cnt < s.length(); cnt++) {
                        ch = s.charAt(cnt);
                        if ((ch >= ' ' && ch <= '~') || ch == '\n') {
                            kbdBuffer[kbdBufferHead] = ch;
                            kbdBufferHead = (kbdBufferHead + 1) % kbdBuffer.length;
                        }
                    }
                    synchronized (this) {
                        notifyAll();
                    }
                }
            } catch (Exception ex) {
                System.err.println("Error during paste operation: " + ex.getMessage());
            }
        }
        e.consume();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        events.add(new ConsoleEvent(e, KEYRELEASED));
        keysDown.remove((Integer) e.getKeyCode());
        // Call all registered handlers
        for (Consumer<KeyEvent> handler : keyReleasedHandlers) handler.accept(e);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        events.add(new ConsoleEvent(e, KEYTYPED));
        // Call all registered handlers
        for (Consumer<KeyEvent> handler : keyTypedHandlers) handler.accept(e);
    }
    @Override
    public void focusGained(FocusEvent e) {
//        System.out.println("[ConsoleCanvas] focusGained event fired!"); // DEBUG
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.FOCUSGAINED);
        notifyMouseHandlers(ce);
        events.add(ce);
    }
    @Override
    public void focusLost(FocusEvent e) {
//        System.out.println("[ConsoleCanvas] focusLost event fired!"); // DEBUG
        ConsoleEvent ce = new ConsoleEvent(e, ConsoleEvent.FOCUSLOST);
        notifyMouseHandlers(ce);
        events.add(ce);
    }
    private void notifyMouseHandlers(ConsoleEvent ce) {
        for (Consumer<ConsoleEvent> handler : mouseHandlers) handler.accept(ce);
    }
    public void addKeyPressedHandler(Consumer<KeyEvent> handler) {
        keyPressedHandlers.add(handler);
    }
    public void addKeyReleasedHandler(Consumer<KeyEvent> handler) {
        keyReleasedHandlers.add(handler);
    }
    public void addKeyTypedHandler(Consumer<KeyEvent> handler) {
        keyTypedHandlers.add(handler);
    }
    public void addMouseHandler(Consumer<ConsoleEvent> handler) {
        mouseHandlers.add(handler);
    }
    public void addActionHandler(Consumer<ConsoleEvent> handler) {
        actionHandlers.add(handler);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        // check if it was a timer
        for (int i = 0; i < timers.size(); i++) {
            if (e.getSource() == timers.get(i)) {
                //update the value of the timer
                timerValues.set(i, timerValues.get(i) + timers.get(i).getDelay());
                return;
            }
        }

        if (e.getSource() != timer) {
            ConsoleEvent ce = new ConsoleEvent(e, ACTIONEVENT);
            events.add(ce);

            // FIRE ACTION HANDLERS
            for (Consumer<ConsoleEvent> handler : actionHandlers) {
                handler.accept(ce);
            }
        }

        // Handle cursor flashing.
        if (cursorFlashing) {
            flashCount = (flashCount + 1) % flashSpeed;
            if (flashCount == 0) {
                synchronized (container) {
                    toggleVisibleCursor();
                }
            }
        }
        repaint();
    }



}
