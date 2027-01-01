// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class UnsupportedTypeException_forStringConversion_2_SDTest {

    @Test
    public void testForStringConversion() {
        // given an object that cannot be converted into a string representation
        Object unsupportedObject = new Object();

        // when the factory method is used to create the exception
        UnsupportedTypeException exception =
                UnsupportedTypeException.forStringConversion(unsupportedObject);

        // then a usable exception instance is returned
        assertThat(exception, Matchers.notNullValue());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // and the created exception can be thrown and caught as such
        try {
            throw exception;
        } catch (UnsupportedTypeException caught) {
            assertSame(exception, caught);
        }

        // the factory method also works for other (non convertible) objects
        Object anotherObject = new StringBuilder("not a string");
        UnsupportedTypeException otherException =
                UnsupportedTypeException.forStringConversion(anotherObject);

        assertThat(otherException, Matchers.notNullValue());
        assertThat(otherException, Matchers.instanceOf(UnsupportedTypeException.class));
    }
}
