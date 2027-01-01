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
        // A simple, well known type: java.lang.String
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("unsupported");

        assertNotNull("forObjectType(Object) must never return null", exception);
        assertTrue("forObjectType(Object) must return an UnsupportedTypeException",
                exception instanceof UnsupportedTypeException);

        String expectedMessage = String.format("No accessor type for class %s available",
                String.class.getCanonicalName());
        assertEquals("The exception message must name the canonical class name of the object",
                expectedMessage, exception.getMessage());

        assertThat(exception.getMessage(), Matchers.containsString("No accessor type for class"));
        assertThat(exception.getMessage(), Matchers.containsString("java.lang.String"));
        assertThat(exception.getMessage(), Matchers.endsWith("available"));

        // A nested type: the canonical name uses dots, not '$'
        UnsupportedTypeException nestedException =
                UnsupportedTypeException.forObjectType(new UnsupportedTypeException_forObjectType_1_SBDTest.Inner());

        assertNotNull("forObjectType(Object) must never return null", nestedException);
        assertEquals(String.format("No accessor type for class %s available",
                        UnsupportedTypeException_forObjectType_1_SBDTest.Inner.class.getCanonicalName()),
                nestedException.getMessage());
        assertThat(nestedException.getMessage(),
                Matchers.containsString(UnsupportedTypeException_forObjectType_1_SBDTest.Inner.class.getCanonicalName()));

        // Two calls must return two distinct exception instances
        assertNotSame("Each call must create a new exception instance",
                exception, UnsupportedTypeException.forObjectType("unsupported"));
    }

    /** Helper type used to verify the canonical name of a nested class. */
    private class Inner {
    }
}
