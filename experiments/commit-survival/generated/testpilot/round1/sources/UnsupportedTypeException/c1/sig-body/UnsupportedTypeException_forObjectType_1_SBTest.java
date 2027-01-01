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
// public static UnsupportedTypeException forObjectType(Object object) {
//         return new UnsupportedTypeException(String.format(
//                 "No accessor type for class %s available", object.getClass().getCanonicalName()));
//     }
public class UnsupportedTypeException_forObjectType_1_SBTest {

    @Test
    public void testForObjectType() {
        Object object = new Object();

        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(object);

        assertNotNull("forObjectType must return an exception instance", exception);
        assertThat(exception, Matchers.instanceOf(UnsupportedTypeException.class));
        assertEquals(
                "No accessor type for class java.lang.Object available",
                exception.getMessage());

        // A different type leads to a correspondingly different message
        UnsupportedTypeException stringException =
                UnsupportedTypeException.forObjectType("some text");
        assertThat(stringException.getMessage(),
                Matchers.is("No accessor type for class java.lang.String available"));
    }
}
