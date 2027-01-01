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
public class UnsupportedTypeException_forStringConversion_2_STest {

    @Test
    public void testForStringConversion() {
        Object object = new Object();

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        // the factory method must always deliver a usable exception instance
        assertThat(exception, Matchers.notNullValue());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // the created exception has to carry a description of the failure
        assertThat(exception.getMessage(), Matchers.notNullValue());
        assertThat(exception.getMessage().length(), Matchers.greaterThan(0));

        // the exception must be usable as a Throwable (message is exposed via toString as well)
        assertThat(exception.toString(), Matchers.containsString(exception.getMessage()));

        // repeated invocation for another unsupported object still yields an exception
        UnsupportedTypeException other =
                UnsupportedTypeException.forStringConversion(Integer.valueOf(42));
        assertThat(other, Matchers.notNullValue());
        assertThat(other, Matchers.instanceOf(UnsupportedTypeException.class));
        assertThat(other.getMessage(), Matchers.notNullValue());
    }
}
