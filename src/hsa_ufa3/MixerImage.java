package hsa_ufa3;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.HashMap;

/**
 * MixerImage provides utility methods for loading, drawing, resizing, flipping,
 * and rotating images on a given canvas. The class uses a Transformation object
 * to apply affine transformations when drawing images.
 * <p>
 * Note: This class assumes that the classes ConsoleCanvas, Transformation,
 * TransformedObject, and FatalError (for error reporting) are defined elsewhere.
 * </p>
 */

public class MixerImage {

    private static final String[] CONTENT_ROOTS = {"", "src/", "./", "./src/"};
    private static final String SRC_PREFIX = "src/";

    private ConsoleCanvas myCanvas;
    private JFrame myFrame;
    private Transform transform;
    private final HashMap<String, BufferedImage> imageCache = new HashMap<>();
    /**
     * Constructs a MixerImage with the specified canvas, transformation, and frame.
     *
     * @param canvas     the canvas used for drawing images
     * @param transform  the Transformation object for applying image transformations
     * @param frame      the JFrame used for UI context (for error reporting)
     */
    public MixerImage(ConsoleCanvas canvas, Transform transform, JFrame frame) {
        this.myFrame = frame;
        this.myCanvas = canvas;
        this.transform = transform;
    }

    /**
     * Attempts to load an image from the given path by trying multiple content roots.
     * If the image cannot be loaded, a FatalError is reported.
     *
     * @param path the relative path to the image file
     * @return a BufferedImage containing the loaded image, or null if not loaded
     */
    public BufferedImage load(String path) {
        // First, check if the image is already cached
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        BufferedImage temp = null;

        // Try loading the image from each possible content root.
        for (String root : CONTENT_ROOTS) {
            try {
                File file = new File(root + path);
                if (file.exists()) {
                    temp = ImageIO.read(file);
                    if (temp != null) {
                        imageCache.put(path, temp); // Cache the loaded image
                        return temp;
                    }
                }
            } catch (Exception e) {

            }
        }

        // If not found, try removing "src/" prefix
        if (path.startsWith(SRC_PREFIX)) {
            String trimmed = path.substring(SRC_PREFIX.length());
            try {
                File file = new File(trimmed);
                if (file.exists()) {
                    temp = ImageIO.read(file);
                    if (temp != null) {
                        imageCache.put(path, temp); // Cache it too
                        return temp;
                    }
                }
            } catch (Exception e) {
            }
        }

        // If still not loaded, show error and return null
        new FatalError("Unable to load Image: " + path, myFrame);
        return null;
    }

    /**
     * Draws the specified image at the given (x, y) location on the canvas.
     * The image is drawn using any transformation associated with it.
     *
     * @param img the image to be drawn; should be a BufferedImage or compatible with it
     * @param x   the x-coordinate where the image should be drawn
     * @param y   the y-coordinate where the image should be drawn
     * @throws RuntimeException if the image fails to draw (e.g., not loaded)
     */
    public void draw(Image img, double x, double y) {
        // Retrieve the transformed object for the image.
        TransformedObject tShape = transform.getOrCreateTransformedObject(img);

        // Get the graphics context from the offscreen canvas.
        Graphics g = myCanvas.getOffscreenGraphics();
        Graphics2D g2d = (Graphics2D) g;

        // Configure anti-aliasing based on the canvas setting.
        if (myCanvas.antiAlias) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        } else {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }

        // Save the original transform and apply the image's transformation.
        AffineTransform originalTransform = g2d.getTransform();
        g2d.setTransform(tShape.getTransform());

        // Draw the image. If drawing fails, report an error.
        boolean success = g2d.drawImage(img, (int) x, (int) y, null);
        if (!success) {
            throw new RuntimeException("Image not loaded or failed to draw.");
        }

        // Restore the original transform.
        g2d.setTransform(originalTransform);
    }



    public void draw(Image img, double x, double y, double width, double height) {
        if (img == null) {
            System.err.println(" MixerImage.draw: image is null.");
            return;
        }

        if (myCanvas == null) {
            System.err.println("MixerImage.draw: canvas is null.");
            return;
        }

        Graphics g = null;
        Graphics2D g2d = null;

        try {
            // Get graphics
            g = myCanvas.getOffscreenGraphics();
            if (!(g instanceof Graphics2D)) {
                System.err.println("MixerImage.draw: graphics context is not Graphics2D.");
                return;
            }

            g2d = (Graphics2D) g;

            if (myCanvas.antiAlias) {
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            } else {
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            }

            // Get transform
            TransformedObject tShape = transform.getOrCreateTransformedObject(img);
            if (tShape == null) {
                System.err.println("MixerImage.draw: TransformedObject is null.");
                return;
            }


            AffineTransform oldTransform = g2d.getTransform();
            g2d.setTransform(tShape.getTransform());

            // Draw image
            boolean success = g2d.drawImage(img, (int)x, (int)y, (int)width, (int)height, myCanvas);
            if (!success) {
                System.err.println("drawImage returned false — image not fully loaded.");
            }

            g2d.setTransform(oldTransform);

        } catch (Exception e) {
            System.err.println("MixerImage.draw: Exception during drawing image.");
            e.printStackTrace();
        }
        // Schedule repaint safely on the EDT
        if (myCanvas.isShowing()) {
            SwingUtilities.invokeLater(() -> myCanvas.repaint());
        }
    }



    /**
     * Resizes the given image to the specified width and height using smooth scaling.
     *
     * @param img   the original image to be resized
     * @param newW  the new width for the image
     * @param newH  the new height for the image
     * @return a BufferedImage containing the resized image
     */
    public BufferedImage resize(Image img, double newW, double newH) {
        Image tmp = img.getScaledInstance((int) newW, (int) newH, Image.SCALE_SMOOTH);
        BufferedImage dimg = new BufferedImage((int) newW, (int) newH, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = dimg.createGraphics();
        g2d.drawImage(tmp, 0, 0, null);
        g2d.dispose();
        return dimg;
    }

    /**
     * Flips the given image vertically and/or horizontally.
     * The image must be an instance of BufferedImage.
     *
     * @param image      the image to be flipped
     * @param vertical   true to flip vertically
     * @param horizontal true to flip horizontally
     * @return a BufferedImage containing the flipped image
     * @throws IllegalArgumentException if the image is not a BufferedImage
     */
    public BufferedImage flip(Image image, boolean vertical, boolean horizontal) {
        if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be a BufferedImage.");
        }
        AffineTransform at = new AffineTransform();

        // Flip vertically if requested.
        if (vertical) {
            at.scale(1, -1);
            at.translate(0, -((BufferedImage) image).getHeight());
        }

        // Flip horizontally if requested.
        if (horizontal) {
            at.scale(-1, 1);
            at.translate(-((BufferedImage) image).getWidth(), 0);
        }

        return transform((BufferedImage) image, at);
    }

    /**
     * Flips an array of images vertically and/or horizontally.
     *
     * @param imgArray   an array of images to be flipped; each image must be a BufferedImage
     * @param horizontal true to flip horizontally
     * @param vertical   true to flip vertically
     * @return an array of flipped images
     */
    public Image[] flip(Image[] imgArray, boolean horizontal, boolean vertical) {
        Image[] result = new Image[imgArray.length];
        for (int i = 0; i < imgArray.length; i++) {
            result[i] = flip(imgArray[i], vertical, horizontal);
        }
        return result;
    }

    /**
     * Rotates the given image by the specified angle in degrees.
     * The image must be an instance of BufferedImage.
     *
     * @param image        the image to be rotated
     * @param angleDegrees the rotation angle in degrees
     * @return a new BufferedImage containing the rotated image
     * @throws IllegalArgumentException if the image is not a BufferedImage
     */
    public static BufferedImage rotate(Image image, double angleDegrees) {
        if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be a BufferedImage.");
        }
        BufferedImage bufImg = (BufferedImage) image;

        // Calculate the dimensions of the rotated image.
        double radians = Math.toRadians(angleDegrees);
        double sin = Math.abs(Math.sin(radians));
        double cos = Math.abs(Math.cos(radians));
        int width = (int) Math.ceil(bufImg.getWidth() * cos + bufImg.getHeight() * sin);
        int height = (int) Math.ceil(bufImg.getWidth() * sin + bufImg.getHeight() * cos);

        // ✅ Create a new BufferedImage with TYPE_INT_ARGB to support transparency
        BufferedImage rotatedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rotatedImage.createGraphics();

        // ✅ Important: Enable alpha compositing
        g2d.setComposite(AlphaComposite.Src);

        // ✅ Also enable high-quality rendering (optional but looks better)
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Compute the transform to center and rotate the image.
        AffineTransform transform = new AffineTransform();
        transform.translate((width - bufImg.getWidth()) / 2.0, (height - bufImg.getHeight()) / 2.0);
        transform.rotate(radians, bufImg.getWidth() / 2.0, bufImg.getHeight() / 2.0);

        g2d.setTransform(transform);
        g2d.drawImage(bufImg, 0, 0, null);
        g2d.dispose();

        return rotatedImage;
    }
    public int getWidth(Image image){
       if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be a BufferedImage.");
        }
        BufferedImage bufImg = (BufferedImage) image;
        return bufImg.getWidth();
    }
        public int getHeight(Image image){
       if (!(image instanceof BufferedImage)) {
            throw new IllegalArgumentException("Image must be a BufferedImage.");
        }
        BufferedImage bufImg = (BufferedImage) image;
        return bufImg.getHeight();
    }


    /**
     * Applies the given AffineTransform to the provided BufferedImage.
     *
     * @param image the original BufferedImage
     * @param at    the AffineTransform to apply
     * @return a new BufferedImage containing the transformed image
     */
    private BufferedImage transform(BufferedImage image, AffineTransform at) {
        BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = newImage.createGraphics();
        g.transform(at);
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return newImage;
    }
}
