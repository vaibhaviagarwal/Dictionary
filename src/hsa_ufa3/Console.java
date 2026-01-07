package hsa_ufa3;

import java.awt.*;
import javax.swing.*;
import java.awt.FlowLayout;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Method;

public class Console extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_HEIGHT = 500;
    private static final int DEFAULT_WIDTH = 650;
    private static final int DEFAULT_FONTSIZE = 12;
    private static final String DEFAULT_NAME = "HSA_UFA Console";

    // The main drawing surface
    public ConsoleCanvas canvas;
    public MixerAudio audio;
    public MixerImage image;
    public MixerShape shape;
    public MixerMouse mouse;
    public MixerText text;
    public MixerComponent component;
    public Transform transform;

    // Instance handler reflection
// Reflection static methods for all event types:
    private static Method mousePressedMethod = null;
    private static Method mouseReleasedMethod = null;
    private static Method mouseClickedMethod = null;
    private static Method mouseMovedMethod = null;
    private static Method mouseDraggedMethod = null;
    private static Method mouseEnteredMethod = null;
    private static Method mouseExitedMethod = null;
    private static Method mouseWheelMovedMethod = null;
    private static Method buttonClickMethod = null;
    private static boolean handlersInitialized = false;
    // Reflection static methods for key events:
    private static Method keyPressedMethod = null;
    private static Method keyReleasedMethod = null;
    private static Method keyTypedMethod = null;
    private static Method focusGainedMethod = null;
    private static Method focusLostMethod = null;

    // --- Constructors ---
    public Console() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_FONTSIZE, DEFAULT_NAME, getCallingClass());
    }

    public Console(int fontSize) {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, fontSize, DEFAULT_NAME, getCallingClass());
    }

    public Console(String name) {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_FONTSIZE, name, getCallingClass());
    }

    public Console(int width, int height) {
        this(width, height, DEFAULT_FONTSIZE, DEFAULT_NAME, getCallingClass());
    }

    public Console(int width, int height, int fontSize) {
        this(width, height, fontSize, DEFAULT_NAME, getCallingClass());
    }

    public Console(int width, int height, String name) {
        this(width, height, DEFAULT_FONTSIZE, name, getCallingClass());
    }

    public Console(Class<?> handlerClass) {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_FONTSIZE, DEFAULT_NAME, handlerClass);
    }

    public Console(int width, int height, int fontSize, String name, Class<?> handlerClass) {
        super(name);
        makeGUI(width, height, fontSize, name);
        canvas.addKeyListener(canvas);
        canvas.addMouseListener(canvas);
        canvas.addMouseMotionListener(canvas);
        canvas.addMouseWheelListener(canvas);
        canvas.addFocusListener(canvas);

        audio = new MixerAudio(this);
        transform = new Transform();

        image = new MixerImage(canvas, transform, this);
        shape = new MixerShape(canvas, transform);
        text = new MixerText(canvas, transform, this);
        component = new MixerComponent(canvas);
        mouse = new MixerMouse(canvas);

        initHandlers();
        canvas.addMouseHandler(e -> {
            Point p = null;   // default
            int button = 0;   // default

            // Only set these for mouse events
            switch (e.type) {
                case ConsoleEvent.MOUSEPRESSED:
                case ConsoleEvent.MOUSERELEASED:
                case ConsoleEvent.MOUSECLICKED:
                case ConsoleEvent.MOUSEMOVED:
                case ConsoleEvent.MOUSEDRAGGED:
                case ConsoleEvent.MOUSEENTERED:
                case ConsoleEvent.MOUSEEXITED:
                    p = e.getPoint();
                    button = e.getButton();
                    break;
            }

            try {
                switch (e.type) {
                    case ConsoleEvent.MOUSEPRESSED:
                        if (mousePressedMethod != null) mousePressedMethod.invoke(null, p, button);
                        break;

                    case ConsoleEvent.MOUSERELEASED:
                        if (mouseReleasedMethod != null) mouseReleasedMethod.invoke(null, p, button);
                        break;
                    case ConsoleEvent.MOUSECLICKED:
                        if (mouseClickedMethod != null) mouseClickedMethod.invoke(null, p, button);
                        break;
                    case ConsoleEvent.MOUSEMOVED:
                        if (mouseMovedMethod != null) mouseMovedMethod.invoke(null, p);
                        break;
                    case ConsoleEvent.MOUSEDRAGGED:
                        if (mouseDraggedMethod != null) mouseDraggedMethod.invoke(null, p, button);
                        break;
                    case ConsoleEvent.MOUSEENTERED:
                        if (mouseEnteredMethod != null) mouseEnteredMethod.invoke(null, p);
                        break;
                    case ConsoleEvent.MOUSEEXITED:
                        if (mouseExitedMethod != null) mouseExitedMethod.invoke(null, p);
                        break;
                    case ConsoleEvent.MOUSEWHEELMOVED:
                        if (mouseWheelMovedMethod != null && mouseWheelMovedMethod.getParameterCount() == 3) {
                            MouseWheelEvent mwe = (MouseWheelEvent) e.getMouseWheelEvent();
                            mouseWheelMovedMethod.invoke(null, mwe.getPoint(), mwe.getWheelRotation(), mwe.getScrollAmount());
                        }
                        else if (mouseWheelMovedMethod != null && mouseWheelMovedMethod.getParameterCount() == 1) {
                            mouseWheelMovedMethod.invoke(null, e.getMouseWheelEvent());
                        }
                        break;
                    case ConsoleEvent.FOCUSGAINED:
                        if (focusGainedMethod != null) {
                            if (focusGainedMethod.getParameterCount() == 0)
                                focusGainedMethod.invoke(null);
                            else
                                focusGainedMethod.invoke(null, (Object) null); // or any Point you want
                        }
                        break;
                    case ConsoleEvent.FOCUSLOST:
                        if (focusLostMethod != null) {
                            if (focusLostMethod.getParameterCount() == 0)
                                focusLostMethod.invoke(null);
                            else
                                focusLostMethod.invoke(null, (Object) null);
                        }
                        break;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        canvas.addActionHandler(e -> {
            Object src = e.getSource();
            if (src instanceof JButton && buttonClickMethod != null) {
                try {
                    buttonClickMethod.invoke(null, (JButton) src);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        canvas.addKeyPressedHandler(e -> {
            if (keyPressedMethod != null) {
                try {
                    keyPressedMethod.invoke(null, e);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        canvas.addKeyReleasedHandler(e -> {
            if (keyReleasedMethod != null) {
                try {
                    keyReleasedMethod.invoke(null, e);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        canvas.addKeyTypedHandler(e -> {
            if (keyTypedMethod != null) {
                try {
                    keyTypedMethod.invoke(null, e);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

    }



    private static void initHandlers() {
        if (handlersInitialized) return;
        handlersInitialized = true;
        try {
            Class<?> mainClass = getMainClass();
            mousePressedMethod = findMethod(mainClass, "onMousePressed", java.awt.Point.class, int.class);
            mouseReleasedMethod = findMethod(mainClass, "onMouseReleased", java.awt.Point.class, int.class);
            mouseClickedMethod = findMethod(mainClass, "onMouseClicked", java.awt.Point.class, int.class);
            mouseDraggedMethod = findMethod(mainClass, "onMouseDragged", java.awt.Point.class, int.class);
            mouseMovedMethod = findMethod(mainClass, "onMouseMoved");
            mouseEnteredMethod = findMethod(mainClass, "onMouseEntered");
            mouseExitedMethod = findMethod(mainClass, "onMouseExited");
            mouseWheelMovedMethod = findMethod(mainClass, "onMouseWheelMoved", java.awt.Point.class, int.class, int.class);
            buttonClickMethod = findMethod(mainClass, "onButtonClick", javax.swing.JButton.class);

            // KEY EVENTS
            keyPressedMethod = findMethod(mainClass, "onKeyPressed", java.awt.event.KeyEvent.class);
            keyReleasedMethod = findMethod(mainClass, "onKeyReleased", java.awt.event.KeyEvent.class);
            keyTypedMethod = findMethod(mainClass, "onKeyTyped", java.awt.event.KeyEvent.class);


            // For focus events: try no-argument first, then with Point
            focusGainedMethod = findMethod(mainClass, "onFocusGained", true);
            if (focusGainedMethod == null)
                focusGainedMethod = findMethod(mainClass, "onFocusGained", java.awt.Point.class);

            focusLostMethod = findMethod(mainClass, "onFocusLost", true);
            if (focusLostMethod == null)
                focusLostMethod = findMethod(mainClass, "onFocusLost", java.awt.Point.class);


        } catch (Exception e) {
            // Ignore
        }
    }


    // Helper to find methods with two parameters
    private static Method findMethod(Class<?> clazz, String name, Class<?> param1, Class<?> param2) {
        try {
            return clazz.getMethod(name, param1, param2);
        } catch (Exception e) {
            return null;
        }
    }

    private static Method findMethod(Class<?> clazz, String name, boolean noArgs) {
        try {
            return clazz.getMethod(name);
        } catch (Exception e) {
            return null;
        }
    }
    private static Method findMethod(Class<?> clazz, String name, Class<?> param) {
        try {
            return clazz.getMethod(name, param);
        } catch (Exception e) {
            return null;
        }
    }
    private static Method findMethod(Class<?> clazz, String name, Class<?>... params) {
        try {
            return clazz.getMethod(name, params);
        } catch (Exception e) {
            return null;
        }
    }

    private static Method findMethod(Class<?> clazz, String name) {
        try {
            return clazz.getMethod(name, java.awt.Point.class);
        } catch (Exception e) {
            return null;
        }
    }




    // Gets the main class
    private static Class<?> getMainClass() {
        // Find the class with the main() method on the stack
        for (StackTraceElement elem : Thread.currentThread().getStackTrace()) {
            try {
                Class<?> clazz = Class.forName(elem.getClassName());
                for (java.lang.reflect.Method m : clazz.getDeclaredMethods()) {
                    if (m.getName().equals("main")) return clazz;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    // --- Use StackWalker to find the calling class ---
    private static Class<?> getCallingClass() {
        try {
            return StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                    .walk(frames -> frames
                            .skip(2) // skip getCallingClass, Console.<init>
                            .findFirst()
                            .map(StackWalker.StackFrame::getDeclaringClass)
                            .orElse(null));
        } catch (Throwable t) {
            return null;
        }
    }


    public ConsoleEvent[] getEvents() {
        ArrayList<ConsoleEvent> active = new ArrayList<ConsoleEvent>();
        for (ConsoleEvent e : canvas.getEvents()) {
            if (!e.isConsumed()) {
                active.add(e);
            }
        }
        return active.toArray(new ConsoleEvent[0]);
    }

    // ... (the rest of your class is unchanged below!) ...

    public int getDrawWidth() {
        return canvas.getWidth();
    }

    public int getDrawHeight() {
        return canvas.getHeight();
    }

    public void clear() {
        canvas.clear();
    }

    @Override
    public int getWidth() {
        return canvas.getWidth();
    }

    @Override
    public int getHeight() {
        return canvas.getHeight();
    }

    public void copyArea(int x, int y, int width, int height, int delta_x, int delta_y) {
        canvas.copyArea(x, y, width, height, delta_x, delta_y);
    }

    public void setColor(Color c) {
        canvas.setColor(c);
    }

    public void setBackgroundColor(Color c) {
        canvas.setBackgroundColor(c);
    }

    public void setPaintMode() {
        canvas.setPaintMode();
    }

    public void setXORMode(Color c) {
        canvas.setXORMode(c);
    }

    public boolean isKeyDown(int key) {
        return canvas.isKeyDown(key);
    }

    public int[] getKeysDown() {
        return canvas.getKeysDown();
    }

    public boolean isMousePressed(int button) {
        for (ConsoleEvent e : getEvents()) {
            if (e.isType(ConsoleEvent.MOUSEPRESSED) && e.getButton() == button) {
                return true;
            }
        }
        return false;
    }

    public Timer addTimer(int interval) {
        return canvas.addTimer(interval);
    }

    public int getTimerValue(Timer myTimer) {
        return canvas.getTimerValue(myTimer);
    }

    public boolean resetTimerValue(Timer myTimer) {
        return canvas.resetTimerValue(myTimer);
    }

    public void clock(double hertz) {
        try {
            TimeUnit.MILLISECONDS.sleep((int) (1000 / hertz));
        } catch (InterruptedException e) {
            System.err.println("Timer was interrupted. Continuing.");
            Thread.currentThread().interrupt();
        }
        if (canvas.getEvents().size() > 10) {
            canvas.clearEvents();
        }
    }

    public void setCursor(int row, int col) {
        canvas.setCursor(row, col);
    }

    public int getColumn() {
        return canvas.getCurrentColumn();
    }

    public int getRow() {
        return canvas.getCurrentRow();
    }

    public int getNumColumns() {
        return canvas.getNumColumns();
    }

    public int getNumRows() {
        return canvas.getNumRows();
    }

    private void printFormatted(String format, Object... args) {
        print(String.format(Locale.US, format, args));
    }

    public void print(String text) {
        canvas.print(text);
    }

    public void println() {
        print("\n");
    }

    public void println(String text) {
        print(text + "\n");
    }

    public void print(byte number) {
        printFormatted("%d", number);
    }

    public void print(byte number, int fieldSize) {
        printFormatted("%" + fieldSize + "d", number);
    }

    public void print(char ch) {
        printFormatted("%s", String.valueOf(ch));
    }

    public void print(char ch, int fieldSize) {
        printFormatted("%" + fieldSize + "s", String.valueOf(ch));
    }

    public void print(double number) {
        printFormatted("%f", number);
    }

    public void print(double number, int fieldSize) {
        printFormatted("%" + fieldSize + "f", number);
    }

    public void print(double number, int fieldSize, int decimalPlaces) {
        printFormatted("%" + fieldSize + "." + decimalPlaces + "f", number);
    }

    public void print(float number) {
        printFormatted("%f", number);
    }

    public void print(float number, int fieldSize) {
        printFormatted("%" + fieldSize + "f", number);
    }

    public void print(float number, int fieldSize, int decimalPlaces) {
        printFormatted("%" + fieldSize + "." + decimalPlaces + "f", number);
    }

    public void print(int number) {
        printFormatted("%d", number);
    }

    public void print(int number, int fieldSize) {
        printFormatted("%" + fieldSize + "d", number);
    }

    public void print(long number) {
        printFormatted("%d", number);
    }

    public void print(long number, int fieldSize) {
        printFormatted("%" + fieldSize + "d", number);
    }

    public void print(short number) {
        print((int) number);
    }

    public void print(short number, int fieldSize) {
        print((int) number, fieldSize);
    }

    public void print(boolean value) {
        printFormatted("%s", String.valueOf(value));
    }

    public void print(boolean value, int fieldSize) {
        printFormatted("%" + fieldSize + "s", String.valueOf(value));
    }

    public void println(byte number) {
        print(number);
        println();
    }

    public void println(byte number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(char ch) {
        print(ch);
        println();
    }

    public void println(char ch, int fieldSize) {
        print(ch, fieldSize);
        println();
    }

    public void println(double number) {
        print(number);
        println();
    }

    public void println(double number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(double number, int fieldSize, int decimalPlaces) {
        print(number, fieldSize, decimalPlaces);
        println();
    }

    public void println(float number) {
        print(number);
        println();
    }

    public void println(float number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(float number, int fieldSize, int decimalPlaces) {
        print(number, fieldSize, decimalPlaces);
        println();
    }

    public void println(int number) {
        print(number);
        println();
    }

    public void println(int number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(long number) {
        print(number);
        println();
    }

    public void println(long number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(short number) {
        print(number);
        println();
    }

    public void println(short number, int fieldSize) {
        print(number, fieldSize);
        println();
    }

    public void println(boolean value) {
        print(value);
        println();
    }

    public void println(boolean value, int fieldSize) {
        print(value, fieldSize);
        println();
    }

    public char getChar() {
        return canvas.getChar(false);
    }

    public boolean readBoolean() {
        String s = readToken().toLowerCase();
        if (s.equals("true")) return true;
        else if (s.equals("false")) return false;
        else {
            new FatalError("Unable to convert \"" + s + "\" to a boolean", this);
            return false;
        }
    }

    public byte readByte() {
        String s = readToken();
        try {
            return Byte.parseByte(s);
        } catch (NumberFormatException e) {
            new FatalError("Unable to convert \"" + s + "\" to a byte", this);
            return 0;
        }
    }

    public double readDouble() {
        String s = readToken();
        return Double.parseDouble(s);
    }

    public float readFloat() {
        String s = readToken();
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            new FatalError("Unable to convert \"" + s + "\" to a float", this);
            return 0.0f;
        }
    }

    public int readInt() {
        String s = readToken();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            new FatalError("Unable to convert \"" + s + "\" to an int", this);
            return 0;
        }
    }

    public String readLine() {
        StringBuilder sb = new StringBuilder();
        char ch;
        do {
            ch = canvas.readChar();
        } while (ch == ' ');
        if (ch == '\n') ch = canvas.readChar();
        while (ch != '\n') {
            sb.append(ch);
            ch = canvas.readChar();
        }
        return sb.toString();
    }

    public long readLong() {
        String s = readToken();
        return Long.parseLong(s);
    }

    public short readShort() {
        String s = readToken();
        return Short.parseShort(s);
    }

    public String readToken() {
        StringBuilder sb = new StringBuilder();
        char ch;
        do {
            ch = canvas.readChar();
        } while (Character.isWhitespace(ch));
        if (ch == '"') {
            ch = canvas.readChar();
            while (ch != '"') {
                sb.append(ch);
                ch = canvas.readChar();
                if (ch == '\n') {
                    new FatalError("No terminating quote for quoted string", this);
                }
            }
            ch = canvas.readChar();
        } else {
            do {
                sb.append(ch);
                ch = canvas.readChar();
            } while (!Character.isWhitespace(ch));
        }
        while (ch == ' ' || ch == '\t') ch = canvas.readChar();
        if (ch != '\n') canvas.ungotChar = (int) ch;
        return sb.toString();
    }

    public void setAntiAliasing(boolean onOff) {
        canvas.setAntiAliasing(onOff);
    }

    public void setFont(Font f) {
        canvas.setFont(f);
    }

    public void close() {
        canvas.stopTimer();
        dispose();
        System.exit(0);
    }

    private void makeGUI(int width, int height, int fontSize, String title) {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Create the main drawing canvas
        canvas = new ConsoleCanvas(width, height, fontSize, title, this);
        canvas.setLayout(null);
        Container content = getContentPane();

        // Use a FlowLayout with zero horizontal and vertical gaps.
        FlowLayout fl = new FlowLayout(FlowLayout.LEFT, 0, 0);
        content.setLayout(fl);

        content.add(canvas);
        setFocusable(true);
        pack();
        setVisible(true);
        canvas.requestFocusInWindow(); // So keys work immediately
//        setFocusable(true);
//        requestFocusInWindow();
    }


    public void animate(String methodName, int fps) {
        Class<?> mainClass = getMainClass(); // your helper for main class lookup
        final Method m;
        try {
            m = mainClass.getMethod(methodName);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        Timer timer = new Timer(1000 / fps, e -> {
            try {
                m.invoke(null);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        timer.start();
    }

    public void animate(Object obj, String methodName, int fps) {
        final Method m;
        try {
            if (obj != null) {
                m = obj.getClass().getMethod(methodName);
            } else {
                Class<?> clazz = getMainClass(); // Or MyMouse.class
                m = clazz.getMethod(methodName);
            }
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            return;
        }

        Timer timer = new Timer(1000 / fps, e -> {
            try {
                m.invoke(obj);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        timer.start();
    }


}
