// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Creates an exception signifying that an object type for which no accessor is
//      * present is requested.
//      *
//      * @param object the unsupported object
//      * @return the exception
//      */
// de.fhlintstone.accessors.UnsupportedTypeException
// public static UnsupportedTypeException forObjectType(Object object)
// public static UnsupportedTypeException forObjectType(Object object) {
//         return new UnsupportedTypeException(String.format(
//                 "No accessor type for class %s available", object.getClass().getCanonicalName()));
//     }
public class UnsupportedTypeException_forObjectType_1_SBDTest {

    @Test
    public void testForObjectType() {
        final Object unsupportedObject = new Object();

        final UnsupportedTypeException exception =
                UnsupportedTypeException.forObjectType(unsupportedObject);

        // an exception instance is returned ...
        assertNotNull("forObjectType must return an exception instance", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // ... whose message names the canonical class name of the unsupported object
        final String expectedMessage = String.format(
                "No accessor type for class %s available",
                unsupportedObject.getClass().getCanonicalName());
        assertEquals("java.lang.Object", unsupportedObject.getClass().getCanonicalName());
        assertEquals(expectedMessage, exception.getMessage());
        assertThat(exception.getMessage(),
                Matchers.containsString("No accessor type for class java.lang.Object available"));

        // a second, different object type produces a matching, independent exception
        final Object otherObject = "not supported";
        final UnsupportedTypeException otherException =
                UnsupportedTypeException.forObjectType(otherObject);

        assertNotNull(otherException);
        assertThat(otherException, Matchers.instanceOf(UnsupportedTypeException.class));
        assertEquals(String.format("No accessor type for class %s available",
                otherObject.getClass().getCanonicalName()), otherException.getMessage());
        assertNotSame("each call must create a new exception", exception, otherException);
    }
}
