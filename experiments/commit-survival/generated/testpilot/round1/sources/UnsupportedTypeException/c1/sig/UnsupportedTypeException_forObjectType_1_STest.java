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
// public static UnsupportedTypeException forObjectType(Object object)
public class UnsupportedTypeException_forObjectType_1_STest {

    @Test
    public void testForObjectType() {
        final Object firstTarget = new Object();
        final Object secondTarget = "some unsupported value";

        // The factory method must hand out a ready to use exception instance.
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(firstTarget);

        assertThat(exception, Matchers.notNullValue());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // The returned object really behaves like the exception it claims to be.
        try {
            throw exception;
        } catch (UnsupportedTypeException thrown) {
            assertThat(thrown, Matchers.sameInstance(exception));
        }

        // Calling the factory again with another object still produces a valid exception.
        UnsupportedTypeException otherException = UnsupportedTypeException.forObjectType(secondTarget);

        assertThat(otherException, Matchers.notNullValue());
        assertThat(otherException, Matchers.instanceOf(UnsupportedTypeException.class));

        // The created exception can be inspected without triggering any further failure.
        assertThat(otherException.getMessage(), Matchers.notNullValue());
        assertThat(otherException.getCause(), Matchers.nullValue());
    }
}
