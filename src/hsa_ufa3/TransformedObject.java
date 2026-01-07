package hsa_ufa3;

import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;

/**
 * TransformedObject encapsulates an object along with an associated AffineTransform.
 * The transform can be modified incrementally by applying translation, rotation,
 * scaling, and shearing operations.
 *
 * <p>
 * This design allows multiple transformations to be composed together, rather than
 * resetting the transform with each call.
 * </p>
 *
 * Additional transformation methods include:
 * <ul>
 *   <li>reset() - resets the transform to the identity.</li>
 *   <li>concatenate(AffineTransform at) - post-concatenates a given transform.</li>
 *   <li>preConcatenate(AffineTransform at) - pre-concatenates a given transform.</li>
 *   <li>invert() - returns the inverse of the current transform.</li>
 *   <li>reflectHorizontally(double centerX) - reflects the object horizontally about a vertical line at centerX.</li>
 *   <li>reflectVertically(double centerY) - reflects the object vertically about a horizontal line at centerY.</li>
 * </ul>
 *
 * @author Don Corea
 */
public class TransformedObject {

   public final Object obj;
   public final AffineTransform transform;

   /**
    * Constructs a TransformedObject for the specified object with an identity transform.
    *
    * @param obj the object to associate with a transform.
    */
   public TransformedObject(Object obj) {
      this.obj = obj;
      this.transform = new AffineTransform();
   }

   /**
    * Applies a translation to the transform.
    *
    * @param tx the translation distance along the x-axis.
    * @param ty the translation distance along the y-axis.
    */
   public void translate(double tx, double ty) {
      transform.translate(tx, ty);
   }

   /**
    * Applies a rotation to the transform.
    *
    * @param theta   the rotation angle in degrees.
    * @param anchorX the x-coordinate of the rotation anchor point.
    * @param anchorY the y-coordinate of the rotation anchor point.
    */
   public void rotate(double theta, double anchorX, double anchorY) {
      transform.rotate(Math.toRadians(theta), anchorX, anchorY);
   }

   /**
    * Applies scaling to the transform.
    *
    * @param sx the scale factor along the x-axis.
    * @param sy the scale factor along the y-axis.
    */
   public void scale(double sx, double sy) {
      transform.scale(sx, sy);
   }

   /**
    * Applies shearing to the transform.
    *
    * @param shx the shear factor along the x-axis.
    * @param shy the shear factor along the y-axis.
    */
   public void shear(double shx, double shy) {
      transform.shear(shx, shy);
   }

   /**
    * Resets the current transform to the identity transform.
    */
   public void reset() {
      transform.setToIdentity();
   }

   /**
    * Post-concatenates the specified AffineTransform with the current transform.
    *
    * @param at the transform to concatenate.
    */
   public void concatenate(AffineTransform at) {
      transform.concatenate(at);
   }

   /**
    * Pre-concatenates the specified AffineTransform with the current transform.
    *
    * @param at the transform to pre-concatenate.
    */
   public void preConcatenate(AffineTransform at) {
      transform.preConcatenate(at);
   }

   /**
    * Returns the inverse of the current transform.
    *
    * @return the inverse AffineTransform.
    * @throws NoninvertibleTransformException if the transform cannot be inverted.
    */
   public AffineTransform invert() throws NoninvertibleTransformException {
      return transform.createInverse();
   }

   /**
    * Reflects the object horizontally about a vertical line at the specified x-coordinate.
    *
    * @param centerX the x-coordinate of the vertical line about which to reflect.
    */
   public void reflectHorizontally(double centerX) {
      // Translate so that centerX is at the origin, scale by -1, then translate back.
      transform.translate(centerX, 0);
      transform.scale(-1, 1);
      transform.translate(-centerX, 0);
   }

   /**
    * Reflects the object vertically about a horizontal line at the specified y-coordinate.
    *
    * @param centerY the y-coordinate of the horizontal line about which to reflect.
    */
   public void reflectVertically(double centerY) {
      // Translate so that centerY is at the origin, scale by -1, then translate back.
      transform.translate(0, centerY);
      transform.scale(1, -1);
      transform.translate(0, -centerY);
   }

   /**
    * Returns the current AffineTransform, which represents the cumulative transformation.
    *
    * @return the current AffineTransform.
    */
   public AffineTransform getTransform() {
      return transform;
   }

   /**
    * Returns the object associated with this TransformedObject.
    *
    * @return the associated object.
    */
   public Object getObject() {
      return obj;
   }
}
