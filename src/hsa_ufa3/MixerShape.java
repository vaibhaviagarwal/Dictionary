
package hsa_ufa3;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * MixerShape provides utility methods for drawing and transforming shapes on a custom canvas.
 * It supports drawing, filling, and creating various shapes with transformation applied.
 * <p>
 * This class depends on external classes such as {@code ConsoleCanvas}, {@code Transformation},
 * and {@code TransformedObject}.
 * </p>
 */

public class MixerShape {

    // Constants representing relative positions for collision detection.
    public static final int ABOVE = 1, BELOW = 2, LEFT = 3, RIGHT = 4;

    private Transform transform;
    private ConsoleCanvas myCanvas;

    /**
     * Constructs a MixerShape with the specified canvas and transformation.
     *
     * @param canvas    the drawing canvas
     * @param transform the transformation handler for shapes
     */
    public MixerShape(ConsoleCanvas canvas, Transform transform) {
        this.myCanvas = canvas;
        this.transform = transform;
    }


    /**
     * Draws the given shape with a default stroke width of 1.
     *
     * @param shape the shape to draw
     */
    public void draw(Shape shape) {
        draw(shape, 1);
    }

    /**
     * Draws the given shape with the specified stroke width.
     * The shape is transformed before drawing.
     *
     * @param shape  the shape to draw
     * @param stroke the stroke width to use; if greater than 1, a thicker stroke is applied
     */
    public void draw(Shape shape, int stroke) {
        // Use the helper method to draw the shape with its transformation.
        drawTransformed(shape, g2d -> {
            if (stroke > 1) {
                g2d.setStroke(new BasicStroke(stroke));
            }
            g2d.draw(shape);
        });
    }

    /**
     * Draws a polyline defined by arrays of x and y coordinates with a default stroke width of 1.
     *
     * @param x the array of x coordinates
     * @param y the array of y coordinates
     * @param n the number of points to draw
     */
    public void drawPolyline(int[] x, int[] y, int n) {
        drawPolyline(x, y, n, 1);
    }

    /**
     * Draws a polyline defined by arrays of x and y coordinates with the specified stroke width.
     *
     * @param x      the array of x coordinates
     * @param y      the array of y coordinates
     * @param n      the number of points to draw
     * @param stroke the stroke width to use; if greater than 1, a thicker stroke is applied
     */
    public void drawPolyline(int[] x, int[] y, int n, int stroke) {
        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawPolyline(x, y, n);
    }

    /**
     * Draws a straight line on the canvas with a default stroke width of 1.
     *
     * @param x1 the starting x coordinate
     * @param y1 the starting y coordinate
     * @param x2 the ending x coordinate
     * @param y2 the ending y coordinate
     */
    public void drawLine(int x1, int y1, int x2, int y2) {
        drawLine(x1, y1, x2, y2, 1);
    }

    /**
     * Draws a straight line on the canvas with the specified stroke width.
     *
     * @param x1     the starting x coordinate
     * @param y1     the starting y coordinate
     * @param x2     the ending x coordinate
     * @param y2     the ending y coordinate
     * @param stroke the stroke width to use; if greater than 1, a thicker stroke is applied
     */
    public void drawLine(int x1, int y1, int x2, int y2, int stroke) {
        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawLine(x1, y1, x2, y2);
    }

    /**
     * Fills the given shape after applying its transformation.
     *
     * @param shape the shape to fill
     */
    public void fill(Shape shape) {
        drawTransformed(shape, g2d -> g2d.fill(shape));
    }

    /**
     * Draws a filled rectangle on the canvas.
     *
     * @param x      the top left x coordinate
     * @param y      the top left y coordinate
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     */
    public void fillRect(int x, int y, int width, int height) {
        Graphics2D g2d = prepareGraphics();
        g2d.fillRect(x, y, width, height);
//        myCanvas.fillRect(x, y, width, height);
    }

    /**
     * Draws a rectangle outline on the canvas.
     *
     * @param x      the top left x coordinate
     * @param y      the top left y coordinate
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     */

    public void drawRect(int x, int y, int width, int height) {
        drawRect(x, y, width, height, 1);
    }

    public void drawRect(int x, int y, int width, int height, int stroke) {
        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawRect(x, y, width, height);
    }

    /**
     * Draws a filled oval inscribed within the specified rectangle.
     *
     * @param x      the top left x coordinate of the rectangle
     * @param y      the top left y coordinate of the rectangle
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     */
    public void fillOval(int x, int y, int width, int height) {
        Graphics2D g2d = prepareGraphics();
        g2d.fillOval(x, y, width, height);
//        myCanvas.fillOval(x, y, width, height);
    }


    /**
     * Draws an oval outline inscribed within the specified rectangle.
     *
     * @param x      the top left x coordinate of the rectangle
     * @param y      the top left y coordinate of the rectangle
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     */
    public void drawOval(int x, int y, int width, int height) {
        drawOval(x, y, width, height, 1);
    }

    public void drawOval(int x, int y, int width, int height, int stroke) {

        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawOval(x, y, width, height);

    }


    public void fillPolygon(int[] x, int [] y, int numPoints){
        Polygon p = new Polygon(x, y, numPoints);
        fill(p);
    }

    public void drawPolygon(int[] x, int [] y, int numPoints){
        Polygon p = new Polygon(x, y, numPoints);
        draw(p);
    }
    public void drawPolygon(int[] x, int [] y, int numPoints, int stroke){
        Polygon p = new Polygon(x, y, numPoints);
        draw(p, stroke);
    }


    /**
     * Creates a star-shaped polygon centered at (x, y) with the specified width and height.
     *
     * @param x      the top left x coordinate of the bounding rectangle
     * @param y      the top left y coordinate of the bounding rectangle
     * @param width  the width of the bounding rectangle
     * @param height the height of the bounding rectangle
     * @return a Polygon representing a star shape
     */
    public Polygon createStar(int x, int y, int width, int height) {
        int numPoints = 5;
        int xc = x + width / 2;
        int yc = y + height / 2;
        Polygon star = new Polygon();

        // Define outer and inner radii based on the bounding rectangle dimensions.
        double outerRadiusX = width / 2.0;
        double outerRadiusY = height / 2.0;
        double innerRadiusX = width / 4.0;
        double innerRadiusY = height / 4.0;

        // Generate star points alternating between outer and inner points.
        for (int i = 0; i < numPoints; i++) {
            double angleOuter = 2 * Math.PI * i / numPoints - Math.PI / 2;
            double angleInner = 2 * Math.PI * i / numPoints - 3 * Math.PI / 10;
            star.addPoint((int) (xc + outerRadiusX * Math.cos(angleOuter)), (int) (yc + outerRadiusY * Math.sin(angleOuter)));
            star.addPoint((int) (xc + innerRadiusX * Math.cos(angleInner)), (int) (yc + innerRadiusY * Math.sin(angleInner)));
        }
        return star;
    }

    public void drawStar(int x, int y, int width, int height){
        drawStar(x,y, width, height, 1);

    }
    public void drawStar(int x, int y, int width, int height, int stroke){
        Polygon p = createStar(x,y, width, height);
        draw(p, stroke);
    }

    /**
     * Creates a maple leaf polygon inscribed in the rectangle defined by (x, y, width, height).
     * The multipliers used for point calculations are empirically determined.
     *
     * @param x      the top left x coordinate of the bounding rectangle
     * @param y      the top left y coordinate of the bounding rectangle
     * @param width  the width of the bounding rectangle
     * @param height the height of the bounding rectangle
     * @return a Polygon representing a maple leaf shape
     */
    public Polygon createMapleLeaf(int x, int y, int width, int height) {
        int[] xPoints = new int[26];
        int[] yPoints = new int[26];

        // Define the bounding rectangle parameters.
        float rx = width;
        float ry = height;
        float xc = x + rx / 2;
        float yc = y + height;

        // The following multipliers are empirically derived to form a maple leaf shape.
        xPoints[0] = (int) (xc + rx * 0.021423);
        yPoints[0] = (int) (yc - ry * 0.215686);

        xPoints[1] = (int) (xc + rx * 0.270780);
        yPoints[1] = (int) (yc - ry * 0.203804);

        xPoints[2] = (int) (xc + rx * 0.271820);
        yPoints[2] = (int) (yc - ry * 0.295752);

        xPoints[3] = (int) (xc + rx * 0.482015);
        yPoints[3] = (int) (yc - ry * 0.411765);

        xPoints[4] = (int) (xc + rx * 0.443046);
        yPoints[4] = (int) (yc - ry * 0.483267);

        xPoints[5] = (int) (xc + rx * 0.500000);
        yPoints[5] = (int) (yc - ry * 0.587435);

        xPoints[6] = (int) (xc + rx * 0.363353);
        yPoints[6] = (int) (yc - ry * 0.619576);

        xPoints[7] = (int) (xc + rx * 0.342287);
        yPoints[7] = (int) (yc - ry * 0.693849);

        xPoints[8] = (int) (xc + rx * 0.153596);
        yPoints[8] = (int) (yc - ry * 0.612537);

        xPoints[9] = (int) (xc + rx * 0.201601);
        yPoints[9] = (int) (yc - ry * 0.918462);

        xPoints[10] = (int) (xc + rx * 0.093001);
        yPoints[10] = (int) (yc - ry * 0.894514);

        xPoints[11] = (int) xc;
        yPoints[11] = (int) (yc - ry);

        xPoints[12] = (int) (xc - rx * 0.093001);
        yPoints[12] = yPoints[10];

        xPoints[13] = (int) (xc - rx * 0.201601);
        yPoints[13] = yPoints[9];

        xPoints[14] = (int) (xc - rx * 0.153596);
        yPoints[14] = yPoints[8];

        xPoints[15] = (int) (xc - rx * 0.342287);
        yPoints[15] = yPoints[7];

        xPoints[16] = (int) (xc - rx * 0.363353);
        yPoints[16] = yPoints[6];

        xPoints[17] = (int) (xc - rx * 0.500000);
        yPoints[17] = yPoints[5];

        xPoints[18] = (int) (xc - rx * 0.443046);
        yPoints[18] = yPoints[4];

        xPoints[19] = (int) (xc - rx * 0.482015);
        yPoints[19] = yPoints[3];

        xPoints[20] = (int) (xc - rx * 0.271820);
        yPoints[20] = yPoints[2];

        xPoints[21] = (int) (xc - rx * 0.2707796);
        yPoints[21] = yPoints[1];

        xPoints[22] = (int) (xc - rx * 0.021423);
        yPoints[22] = yPoints[0];

        xPoints[23] = xPoints[22];
        yPoints[23] = (int) yc;

        xPoints[24] = xPoints[0];
        yPoints[24] = yPoints[23];

        xPoints[25] = xPoints[0];
        yPoints[25] = yPoints[0];

        return new Polygon(xPoints, yPoints, 26);
    }

    public void drawMapleLeaf(int x, int y, int width, int height, int stroke) {
        Polygon p = createMapleLeaf(x,y, width, height);
        draw(p, stroke);
    }
    public void drawMapleLeaf(int x, int y, int width, int height) {
        drawMapleLeaf(x, y, width, height, 1);
    }


    /**
     * Draws an arc outline inscribed in the rectangle defined by (x, y, width, height).
     * Only part of the oval is drawn as specified by the arc angles.
     *
     * @param x          the top left x coordinate of the rectangle
     * @param y          the top left y coordinate of the rectangle
     * @param width      the width of the rectangle in pixels
     * @param height     the height of the rectangle in pixels
     * @param startAngle the starting angle of the arc in degrees
     * @param arcAngle   the angular extent of the arc in degrees
     */

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        drawArc(x, y, width, height, startAngle, arcAngle, 1);
    }

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle, int stroke) {

        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawArc(x, y, width, height, startAngle, arcAngle);
    }

    /**
     * Draws a filled arc (pie slice) inscribed in the rectangle defined by (x, y, width, height).
     *
     * @param x          the top left x coordinate of the rectangle
     * @param y          the top left y coordinate of the rectangle
     * @param width      the width of the rectangle in pixels
     * @param height     the height of the rectangle in pixels
     * @param startAngle the starting angle of the arc in degrees
     * @param arcAngle   the angular extent of the arc in degrees
     */
    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
//        myCanvas.fillArc(x, y, width, height, startAngle, arcAngle);
        Graphics2D g2d = prepareGraphics();
        g2d.fillArc(x, y, width, height, startAngle, arcAngle);
    }

    /**
     * Draws a rectangle outline with rounded corners.
     *
     * @param x       the top left x coordinate of the rectangle
     * @param y       the top left y coordinate of the rectangle
     * @param width   the width of the rectangle in pixels
     * @param height  the height of the rectangle in pixels
     * @param xRadius the horizontal radius for the rounded corners
     * @param yRadius the vertical radius for the rounded corners
     */
    public void drawRoundRect(int x, int y, int width, int height, int xRadius, int yRadius) {
        drawRoundRect(x, y, width, height, xRadius, yRadius, 1);
    }

    public void drawRoundRect(int x, int y, int width, int height, int xRadius, int yRadius, int stroke) {
        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.drawRoundRect(x, y, width, height, xRadius, yRadius);
    }


    /**
     * Draws a filled rectangle with rounded corners.
     *
     * @param x       the top left x coordinate of the rectangle
     * @param y       the top left y coordinate of the rectangle
     * @param width   the width of the rectangle in pixels
     * @param height  the height of the rectangle in pixels
     * @param xRadius the horizontal radius for the rounded corners
     * @param yRadius the vertical radius for the rounded corners
     */
    public void fillRoundRect(int x, int y, int width, int height, int xRadius, int yRadius) {
        Graphics2D g2d = prepareGraphics();
        g2d.fillRoundRect(x, y, width, height, xRadius, yRadius);
    }


    /**
     * Draws a 3D rectangle outline.
     *
     * @param x      the top left x coordinate of the rectangle
     * @param y      the top left y coordinate of the rectangle
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     * @param raised true to draw the rectangle as raised; false for a sunk effect
     */
    public void draw3DRect(int x, int y, int width, int height, boolean raised) {
        draw3DRect(x, y, width, height, raised, 1);
    }

    public void draw3DRect(int x, int y, int width, int height, boolean raised, int stroke) {
        Graphics2D g2d = prepareGraphics();
        if (stroke > 1) {
            g2d.setStroke(new BasicStroke(stroke));
        }
        g2d.draw3DRect(x, y, width, height, raised);
    }


    /**
     * Draws a filled 3D rectangle.
     *
     * @param x      the top left x coordinate of the rectangle
     * @param y      the top left y coordinate of the rectangle
     * @param width  the width of the rectangle in pixels
     * @param height the height of the rectangle in pixels
     * @param raised true to draw the rectangle as raised; false for a sunk effect
     */
    public void fill3DRect(int x, int y, int width, int height, boolean raised) {
//        myCanvas.fill3DRect(x, y, width, height, raised);
        Graphics2D g2d = prepareGraphics();
        g2d.fill3DRect(x, y, width, height, raised);
    }


    /**
     * Translates the given shape in place by modifying its coordinates directly,
     * when possible. Unsupported shapes will be skipped with a warning.
     *
     * @param shape the shape to move
     * @param dx    the change in x direction
     * @param dy    the change in y direction
     */
    /**
     * Translates the given shape in place by modifying its coordinates directly,
     * when possible. Unsupported shapes will be skipped with a warning.
     *
     * @param shape the shape to move
     * @param dx    the change in x direction
     * @param dy    the change in y direction
     */
    public void translate(Shape shape, int dx, int dy) {
        if (shape instanceof Rectangle) {
            ((Rectangle) shape).translate(dx, dy);
        } else if (shape instanceof Rectangle2D.Double) {
            Rectangle2D.Double r = (Rectangle2D.Double) shape;
            r.x += dx;
            r.y += dy;
        } else if (shape instanceof Rectangle2D.Float) {
            Rectangle2D.Float r = (Rectangle2D.Float) shape;
            r.x += dx;
            r.y += dy;
        } else if (shape instanceof Ellipse2D.Double) {
            Ellipse2D.Double e = (Ellipse2D.Double) shape;
            e.x += dx;
            e.y += dy;
        } else if (shape instanceof Ellipse2D.Float) {
            Ellipse2D.Float e = (Ellipse2D.Float) shape;
            e.x += dx;
            e.y += dy;
        } else if (shape instanceof RoundRectangle2D.Double) {
            RoundRectangle2D.Double rr = (RoundRectangle2D.Double) shape;
            rr.x += dx;
            rr.y += dy;
        } else if (shape instanceof RoundRectangle2D.Float) {
            RoundRectangle2D.Float rr = (RoundRectangle2D.Float) shape;
            rr.x += dx;
            rr.y += dy;
        } else if (shape instanceof Arc2D.Double) {
            Arc2D.Double arc = (Arc2D.Double) shape;
            arc.x += dx;
            arc.y += dy;
        } else if (shape instanceof Arc2D.Float) {
            Arc2D.Float arc = (Arc2D.Float) shape;
            arc.x += dx;
            arc.y += dy;
        } else if (shape instanceof Polygon) {
            Polygon p = (Polygon) shape;
            for (int i = 0; i < p.npoints; i++) {
                p.xpoints[i] += dx;
                p.ypoints[i] += dy;
            }
            p.invalidate(); // Recalculate bounds
        } else if (shape instanceof Path2D.Double || shape instanceof Path2D.Float) {
            // No direct way to mutate Path2D — recommend recreating or skipping
            System.err.println("Warning: Cannot directly translate Path2D shape.");
        } else {
            System.err.println("Warning: translate() not supported for shape: " + shape.getClass().getSimpleName());
        }
    }



    /**
     * Clears a rectangular area on the canvas.
     *
     * @param x      the top left x coordinate of the area
     * @param y      the top left y coordinate of the area
     * @param width  the width of the area in pixels
     * @param height the height of the area in pixels
     */
    public void clearRect(int x, int y, int width, int height) {
        myCanvas.clearRect(x, y, width, height);
    }

    /**
     * Determines if two shapes have collided by intersecting their transformed areas.
     *
     * @param sourceOG      the first shape to test
     * @param destinationOG the second shape to test
     * @return true if the transformed shapes intersect; false otherwise
     */
    public boolean hasCollided(Shape sourceOG, Shape destinationOG) {
        TransformedObject tShape = transform.getOrCreateTransformedObject(sourceOG);
        TransformedObject tOther = transform.getOrCreateTransformedObject(destinationOG);

        Shape transformedShape1 = tShape.transform.createTransformedShape((Shape) tShape.obj);
        Shape transformedShape2 = tOther.transform.createTransformedShape((Shape) tOther.obj);

        Area areaA = new Area(transformedShape1);
        areaA.intersect(new Area(transformedShape2));
        return !areaA.isEmpty();
    }

    /**
     * Returns the bounding rectangle for the specified image.
     * The image must be an instance of {@code BufferedImage}.
     *
     * @param image the image for which to get the bounding rectangle
     * @return a {@code Rectangle} representing the image bounds
     * @throws IllegalArgumentException if the image is not a BufferedImage
     */
    public Rectangle getRectangle(Image image) {
        if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be an instance of BufferedImage.");
        }
        BufferedImage bufferedImage = (BufferedImage) image;
        return new Rectangle(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight());
    }

    public Rectangle getRectangle(String text) {
        Graphics g = myCanvas.getOffscreenGraphics();
        FontMetrics fm = g.getFontMetrics(myCanvas.getStringFont());
        int width = fm.stringWidth(text);
        int height = fm.getHeight();
        return new Rectangle(0, 0, width, height);
    }




    /**
     * Returns the bounding {@code Rectangle2D} for the specified image.
     * The image must be an instance of {@code BufferedImage}.
     *
     * @param image the image for which to get the bounding rectangle
     * @return a {@code Rectangle2D.Double} representing the image bounds
     * @throws IllegalArgumentException if the image is not a BufferedImage
     */
    public Rectangle2D.Double getRectangle2D(Image image) {
        if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be an instance of BufferedImage.");
        }
        BufferedImage bufferedImage = (BufferedImage) image;
        return new Rectangle2D.Double(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight());
    }

    /**
     * Determines the relative position of a source shape with respect to a destination shape.
     * Returns one of the constants {@code ABOVE}, {@code BELOW}, {@code LEFT}, {@code RIGHT},
     * or 0 if undetermined.
     *
     * @param sourceOG      the source shape
     * @param destinationOG the destination shape
     * @return an integer representing the relative position of the source shape
     */
    public int getRelativePosition(Shape sourceOG, Shape destinationOG) {
        TransformedObject tShape = transform.getOrCreateTransformedObject(sourceOG);
        TransformedObject tOther = transform.getOrCreateTransformedObject(destinationOG);

        Shape transformedShape1 = tShape.transform.createTransformedShape((Shape) tShape.obj);
        Shape transformedShape2 = tOther.transform.createTransformedShape((Shape) tOther.obj);

        Rectangle source = transformedShape1.getBounds();
        Rectangle destination = transformedShape2.getBounds();

        // Check vertical alignment: if the source's center is within the destination's horizontal bounds.
        if (source.getCenterX() < destination.getMaxX() && source.getCenterX() > destination.getMinX()) {
            if (source.getCenterY() < destination.getCenterY()) {
                return ABOVE;
            } else {
                return BELOW;
            }
        }
        // Check horizontal alignment: if the source's center is within the destination's vertical bounds.
        else if (source.getCenterY() < destination.getMaxY() && source.getCenterY() > destination.getMinY()) {
            if (source.getCenterX() < destination.getCenterX()) {
                return LEFT;
            } else {
                return RIGHT;
            }
        }
        return 0; // Unable to determine relative position
    }

    /**
     * Prepares and returns a {@code Graphics2D} object configured with anti-aliasing
     * and the current foreground color from the canvas.
     *
     * @return a configured {@code Graphics2D} object for drawing
     */
    private Graphics2D prepareGraphics() {
        Graphics g = myCanvas.getOffscreenGraphics();
        Graphics2D g2d = (Graphics2D) g;
        // Enable anti-aliasing based on the canvas setting.
        if (myCanvas.antiAlias) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        } else {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }
        g2d.setColor(myCanvas.getForegroundColor());
        return g2d;
    }

    /**
     * A helper method that applies the transformation associated with the given shape,
     * executes the provided drawing action, and then restores the original graphics transform.
     *
     * @param shape  the shape whose transformation should be applied
     * @param action a drawing action that accepts a {@code Graphics2D} object
     */
    private void drawTransformed(Shape shape, Consumer<Graphics2D> action) {
        TransformedObject tShape = transform.getOrCreateTransformedObject(shape);
        Graphics2D g2d = prepareGraphics();
        AffineTransform originalTransform = g2d.getTransform();
        g2d.setTransform(tShape.getTransform());
        action.accept(g2d);
        g2d.setTransform(originalTransform);
    }

    public double distanceBetweenCenters(Shape a, Shape b) {
        Rectangle r1 = a.getBounds();
        Rectangle r2 = b.getBounds();

        double x1 = r1.getCenterX();
        double y1 = r1.getCenterY();
        double x2 = r2.getCenterX();
        double y2 = r2.getCenterY();

        return Math.hypot(x2 - x1, y2 - y1);
    }
    // ****************************
    // ***** Geometry Utility Methods
    // ****************************

    /**
     * Computes the distance between a point and a line segment.
     *
     * @param xc x-coordinate of the point
     * @param yc y-coordinate of the point
     * @param xa x-coordinate of the start of the line segment
     * @param ya y-coordinate of the start of the line segment
     * @param xb x-coordinate of the end of the line segment
     * @param yb y-coordinate of the end of the line segment
     * @return the distance between the point and the line segment, or Double.MAX_VALUE if not applicable
     */
    public static double distancePointLine(int xc, int yc, int xa, int ya, int xb, int yb) {
        int xdiff = xb - xa;
        int ydiff = yb - ya;
        long l2 = (long) (xdiff * xdiff + ydiff * ydiff);
        if (l2 == 0L) {
            return distance(xa, ya, xc, yc);
        } else {
            double rnum = ((ya - yc) * (ya - yb) - (xa - xc) * (xb - xa));
            double r = rnum / l2;
            if (r >= 0.0 && r <= 1.0) {
                double xi = xa + r * xdiff;
                double yi = ya + r * ydiff;
                double xd = xc - xi;
                double yd = yc - yi;
                return Math.sqrt(xd * xd + yd * yd);
            } else {
                return Double.MAX_VALUE;
            }
        }
    }

    /**
     * Returns the Euclidean distance between two points.
     *
     * @param x1 x-coordinate of the first point
     * @param y1 y-coordinate of the first point
     * @param x2 x-coordinate of the second point
     * @param y2 y-coordinate of the second point
     * @return the distance between the two points
     */
    public static double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
    }
}
