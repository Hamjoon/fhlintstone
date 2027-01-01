// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class UnsupportedTypeException_forStringConversion_2_SBDTest {

    /** Helper type used to check the canonical class name inside the message. */
    private static class Sample {
    }

    @Test
    public void testForStringConversion() {
        // A plain java.lang.Object instance
        Object object = new Object();

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        // The factory must always deliver a usable exception instance
        assertNotNull("forStringConversion must not return null", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertThat(exception, Matchers.instanceOf(Throwable.class));

        // The message has to name the canonical class of the given object
        assertEquals(
                "An instance of class java.lang.Object cannot be converted to a string representation",
                exception.getMessage());

        // A second object with another (nested) class shows the pattern is generic
        UnsupportedTypeException other =
                UnsupportedTypeException.forStringConversion(new Sample());

        assertThat(other.getMessage(),
                Matchers.containsString(
                        "de.fhlintstone.accessors.UnsupportedTypeException_forStringConversion_2_SBDTest.Sample"));
        assertThat(other.getMessage(),
                Matchers.startsWith("An instance of class "));
        assertThat(other.getMessage(),
                Matchers.endsWith("cannot be converted to a string representation"));
    }
}
