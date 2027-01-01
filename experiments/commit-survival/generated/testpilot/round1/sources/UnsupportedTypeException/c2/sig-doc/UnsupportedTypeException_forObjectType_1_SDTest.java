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
public class UnsupportedTypeException_forObjectType_1_SDTest {

    @Test
    public void testForObjectType() {
        // An arbitrary object whose type has no registered accessor.
        Object unsupportedObject = new Object();

        UnsupportedTypeException exception =
                UnsupportedTypeException.forObjectType(unsupportedObject);

        // The factory must always deliver an exception instance ...
        assertThat(exception, Matchers.notNullValue());
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertTrue(exception instanceof UnsupportedTypeException);

        // ... and it must be usable as a (throwable) exception.
        assertTrue(exception instanceof Throwable);

        // Calling the factory again yields an equivalent, independent exception.
        UnsupportedTypeException secondException =
                UnsupportedTypeException.forObjectType(new Object());
        assertThat(secondException, Matchers.notNullValue());
        assertNotSame(exception, secondException);
    }
}
