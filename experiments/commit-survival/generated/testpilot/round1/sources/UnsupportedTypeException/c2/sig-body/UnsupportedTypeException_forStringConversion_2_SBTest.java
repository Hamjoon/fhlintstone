// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.UnsupportedTypeException
// public static UnsupportedTypeException forStringConversion(Object object)
// public static UnsupportedTypeException forStringConversion(Object object) {
//         return new UnsupportedTypeException(String.format(
//                 "An instance of class %s cannot be converted to a string representation",
//                 object.getClass().getCanonicalName()));
//     }
public class UnsupportedTypeException_forStringConversion_2_SBTest {

    @Test
    public void testForStringConversion() {
        // given
        Object object = Integer.valueOf(42);

        // when
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        // then
        assertNotNull("forStringConversion must create an exception instance", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "An instance of class java.lang.Integer cannot be converted to a string representation",
                exception.getMessage());

        // and the canonical name of the passed object is used in the message
        Object otherObject = new StringBuilder("text");
        UnsupportedTypeException otherException =
                UnsupportedTypeException.forStringConversion(otherObject);

        assertNotNull(otherException);
        assertTrue(
                "The message should contain the canonical class name of the object",
                otherException.getMessage()
                        .contains("An instance of class java.lang.StringBuilder cannot be converted to a string representation"));
    }
}
