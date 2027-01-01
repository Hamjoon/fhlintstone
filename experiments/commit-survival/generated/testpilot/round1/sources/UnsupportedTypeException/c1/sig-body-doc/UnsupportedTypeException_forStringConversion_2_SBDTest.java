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
//      * Creates an exception signifying that an object cannot be converted to a
//      * string representation
//      *
//      * @param object the object that can not be converted to a string representation
//      * @return the exception
//      */
// de.fhlintstone.accessors.UnsupportedTypeException
// public static UnsupportedTypeException forStringConversion(Object object)
// public static UnsupportedTypeException forStringConversion(Object object) {
//         return new UnsupportedTypeException(String.format(
//                 "An instance of class %s cannot be converted to a string representation",
//                 object.getClass().getCanonicalName()));
//     }
public class UnsupportedTypeException_forStringConversion_2_SBDTest {

    @Test
    public void testForStringConversion() {
        Object object = new Sample();

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        assertNotNull("forStringConversion must return an exception", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "An instance of class de.fhlintstone.accessors.UnsupportedTypeException_forStringConversion_2_SBDTest.Sample cannot be converted to a string representation",
                exception.getMessage());
    }

    private static class Sample {
    }
}
