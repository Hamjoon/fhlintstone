// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.UnsupportedTypeException
// public static UnsupportedTypeException forObjectType(Object object)
// public static UnsupportedTypeException forObjectType(Object object) {
//         return new UnsupportedTypeException(String.format(
//                 "No accessor type for class %s available", object.getClass().getCanonicalName()));
//     }
public class UnsupportedTypeException_forObjectType_1_SBTest {

    @Test
    public void testForObjectType() {
        // an object whose canonical class name is known
        Object object = new Object();

        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(object);

        // the factory method must actually create an exception
        assertNotNull("forObjectType(Object) must return an exception instance", exception);
        assertTrue("forObjectType(Object) must return an UnsupportedTypeException",
                exception instanceof UnsupportedTypeException);

        // the message must contain the canonical name of the runtime class
        assertEquals("No accessor type for class java.lang.Object available", exception.getMessage());
        assertThat(exception.getMessage(), Matchers.containsString("java.lang.Object"));

        // the runtime class of the passed object is used, not a declared type
        Object another = "some text";
        UnsupportedTypeException anotherException = UnsupportedTypeException.forObjectType(another);

        assertNotNull(anotherException);
        assertEquals("No accessor type for class java.lang.String available", anotherException.getMessage());
        assertThat(anotherException.getMessage(), Matchers.containsString("java.lang.String"));
    }
}
