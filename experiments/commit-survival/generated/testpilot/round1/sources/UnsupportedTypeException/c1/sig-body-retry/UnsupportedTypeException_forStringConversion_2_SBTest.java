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
        Object object = new Object();

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        // A new exception instance is returned ...
        assertNotNull("forStringConversion must return an exception", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // ... whose message names the canonical class name of the given object ...
        String expectedMessage = String.format(
                "An instance of class %s cannot be converted to a string representation",
                Object.class.getCanonicalName());
        assertEquals(expectedMessage, exception.getMessage());

        // The same holds for another type, e.g. a mocked object.
        // Note: a Mockito mock is created as a subclass of the mocked type, so the
        // canonical name used in the message is the one of the mock's runtime class,
        // not the one of the mocked interface itself.
        Runnable mocked = Mockito.mock(Runnable.class);
        UnsupportedTypeException mockedException = UnsupportedTypeException.forStringConversion(mocked);

        assertNotNull(mockedException);
        assertThat(mockedException, Matchers.instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "An instance of class " + mocked.getClass().getCanonicalName()
                        + " cannot be converted to a string representation",
                mockedException.getMessage());
    }
}
