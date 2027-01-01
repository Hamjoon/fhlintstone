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
public class UnsupportedTypeException_forStringConversion_2_SDTest {

    @Test
    public void testForStringConversion() {
        final Object object = new Object() {
            @Override
            public String toString() {
                return "unconvertible-object";
            }
        };

        // The factory method must deliver a usable exception instance ...
        final UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(object);

        assertNotNull("forStringConversion(Object) must not return null", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // ... and it must be usable as a regular (checked) exception, i.e. it can be
        // created without side effects and thrown / caught by its declared type.
        try {
            throw exception;
        } catch (final UnsupportedTypeException caught) {
            assertSame("the thrown exception must be the created instance", exception, caught);
        }

        // Calling the factory again yields an independent exception instance.
        final UnsupportedTypeException second =
                UnsupportedTypeException.forStringConversion(object);
        assertNotNull(second);
        assertThat(second, Matchers.instanceOf(UnsupportedTypeException.class));
    }
}
