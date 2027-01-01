// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.UnsupportedTypeException
// public static UnsupportedTypeException forStringConversion(Object object)
public class UnsupportedTypeException_forStringConversion_2_STest {

    @Test
    public void testForStringConversion() {
        final Object object = new Object();

        final UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(object);

        // the factory method must deliver a usable exception instance ...
        assertThat(exception, Matchers.notNullValue());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertThat(exception, Matchers.instanceOf(Throwable.class));

        // ... which can be thrown and caught as an UnsupportedTypeException ...
        try {
            throw exception;
        } catch (final UnsupportedTypeException thrown) {
            assertSame(exception, thrown);
        }

        // ... and every call creates its own exception instance
        final UnsupportedTypeException other = UnsupportedTypeException.forStringConversion(object);
        assertThat(other, Matchers.notNullValue());
        assertThat(other, Matchers.not(Matchers.sameInstance(exception)));
    }
}
