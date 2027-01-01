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
        final Object object = new Object();

        final UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(object);

        // the factory method must always deliver a usable exception instance
        assertNotNull("forObjectType(Object) must not return null", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));

        // the created exception should carry a meaningful message
        final String message = exception.getMessage();
        assertThat("the exception must provide a message", message, Matchers.notNullValue());
        assertThat("the message must not be blank", message.trim(), Matchers.not(Matchers.emptyString()));

        // the exception stays a RuntimeException, so it can be thrown without a declaration
        assertThat(exception, Matchers.instanceOf(RuntimeException.class));

        // calling the factory method again for another object yields an independent instance
        final Object other = new StringBuilder("unsupported");
        final UnsupportedTypeException otherException = UnsupportedTypeException.forObjectType(other);
        assertNotNull(otherException);
        assertThat(otherException, Matchers.instanceOf(UnsupportedTypeException.class));
        assertThat(otherException, Matchers.not(Matchers.sameInstance(exception)));
        assertThat(otherException.getMessage(), Matchers.notNullValue());
    }
}
