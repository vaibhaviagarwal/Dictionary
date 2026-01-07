package hsa_ufa3;

import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;
import java.util.ArrayList;

/**
 * The Transformation class manages a collection of {@link TransformedObject} instances.
 * Each {@code TransformedObject} encapsulates an object along with an associated
 * {@code AffineTransform} that defines how the object is transformed (translated, rotated, scaled, or sheared).
 * <p>
 * This class provides methods to apply and compose various affine transformations to objects,
 * as well as utility methods to retrieve, combine, invert, and remove these transformations.
 * </p>
 *
 * <p>
 * Additional transformation operations include:
 * <ul>
 *   <li>Resetting the transform to the identity matrix.</li>
 *   <li>Concatenating or pre-concatenating an external transform.</li>
 *   <li>Inverting the current transform.</li>
 *   <li>Reflecting the object horizontally or vertically about a specified axis.</li>
 * </ul>
 * </p>
 *
 * @author
 *   Don Corea - Updated version
 */
public class Transform {

   /**
    * A list of TransformedObject instances that hold the objects and their associated transforms.
    */
   private ArrayList<TransformedObject> myObjects;

   /**
    * Constructs a new Transformation instance.
    * Initializes an empty list to store TransformedObject instances.
    */
   public Transform(){
      myObjects = new ArrayList<TransformedObject>();
   }

   /**
    * Applies a translation to the transformation associated with the given object.
    *
    * @param obj the object to translate
    * @param tx  the translation distance along the x-axis
    * @param ty  the translation distance along the y-axis
    */
   public void translate(Object obj, double tx, double ty) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.translate(tx, ty);
   }

   /**
    * Applies a rotation to the transformation associated with the given object.
    *
    * @param obj     the object to rotate
    * @param degrees the rotation angle in degrees
    * @param x       the x-coordinate of the rotation anchor point
    * @param y       the y-coordinate of the rotation anchor point
    */
   public void rotate(Object obj, double degrees, double x, double y) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.rotate(degrees, x, y);
   }

   /**
    * Applies scaling to the transformation associated with the given object.
    *
    * @param obj the object to scale
    * @param sx  the scale factor along the x-axis
    * @param sy  the scale factor along the y-axis
    */
   public void scale(Object obj, double sx, double sy) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.scale(sx, sy);
   }

   /**
    * Applies shearing to the transformation associated with the given object.
    *
    * @param obj  the object to shear
    * @param shx the shear factor along the x-axis
    * @param shy the shear factor along the y-axis
    */
   public void shear(Object obj, double shx, double shy) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.shear(shx, shy);
   }

   // ----------------------
   // Additional Transformation Methods
   // ----------------------

   /**
    * Resets the transformation associated with the given object to the identity transform.
    *
    * @param obj the object whose transformation is to be reset
    */
   public void reset(Object obj) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.reset();
   }


   /**
    * Returns the inverse of the current transformation associated with the given object.
    *
    * @param obj the object whose transformation is to be inverted
    * @return the inverse {@code AffineTransform}
    * @throws NoninvertibleTransformException if the transform cannot be inverted
    */
   public AffineTransform invert(Object obj) throws NoninvertibleTransformException {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      return tObj.invert();
   }

   /**
    * Reflects the given object horizontally about a vertical line at the specified x-coordinate.
    *
    * @param obj     the object to reflect
    * @param centerX the x-coordinate of the vertical axis of reflection
    */
   public void reflectHorizontally(Object obj, double centerX) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.reflectHorizontally(centerX);
   }

   /**
    * Reflects the given object vertically about a horizontal line at the specified y-coordinate.
    *
    * @param obj     the object to reflect
    * @param centerY the y-coordinate of the horizontal axis of reflection
    */
   public void reflectVertically(Object obj, double centerY) {
      TransformedObject tObj = getOrCreateTransformedObject(obj);
      tObj.reflectVertically(centerY);
   }

   // ----------------------
   // Object Management
   // ----------------------

   /**
    * Retrieves the {@code TransformedObject} associated with the given object.
    * If no association exists, a new one is created, added to the collection, and returned.
    *
    * @param obj the object for which to retrieve the transformation
    * @return the {@code TransformedObject} associated with the object
    */
 TransformedObject getOrCreateTransformedObject(Object obj) {
      for (int i = 0; i < myObjects.size(); i++){

         if (myObjects.get(i).obj == obj){
            return myObjects.get(i);
         }
      }
      TransformedObject newObj = new TransformedObject(obj);
      myObjects.add(newObj);
      return newObj;
   }

   /**
    * Removes the transformation associated with the specified object.
    *
    * @param obj the object whose transformation is to be removed
    */
   public void removeShape(Object obj){
      for (int i = 0; i < myObjects.size(); i++){
         if (myObjects.get(i).obj.equals(obj)){
            myObjects.remove(i);
            break;
         }
      }
   }
}
