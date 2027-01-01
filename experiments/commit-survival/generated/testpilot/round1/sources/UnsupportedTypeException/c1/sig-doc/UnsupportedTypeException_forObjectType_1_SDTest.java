// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class UnsupportedTypeException_forObjectType_1_SDTest {

    @Test
    public void testForObjectType() {
        // an arbitrary object whose type has no accessor registered
        Object unsupportedObject = new Object();

        // exercise the factory method under test
        UnsupportedTypeException exception =
                UnsupportedTypeException.forObjectType(unsupportedObject);

        // the factory must never return null, it has to hand out the exception
        assertNotNull("forObjectType(Object) must return an exception instance", exception);

        // the returned object has to be of the declared exception type
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // the exception should describe the unsupported type, so a message is expected
        String message = exception.getMessage();
        assertNotNull("the created exception must carry a message", message);
        assertFalse("the created exception must carry a non-empty message",
                message.trim().isEmpty());

        // calling the factory again with another object yields an independent exception
        UnsupportedTypeException otherException =
                UnsupportedTypeException.forObjectType("some string");
        assertNotNull("forObjectType(Object) must also work for other object types",
                otherException);
        assertThat(otherException, Matchers.instanceOf(UnsupportedTypeException.class));
        assertNotSame("each call must create a new exception instance",
                exception, otherException);
    }
}
