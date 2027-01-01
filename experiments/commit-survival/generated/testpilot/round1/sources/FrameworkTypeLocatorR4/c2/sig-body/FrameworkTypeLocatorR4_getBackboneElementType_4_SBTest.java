// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getBackboneElementType()
// @Override
//     public TypeName getBackboneElementType() {
//         return BACKBONE_ELEMENT;
//     }
public class FrameworkTypeLocatorR4_getBackboneElementType_4_SBTest {

    @Test
    public void testGetBackboneElementType() throws Exception {
        // Create an instance that executes the real implementation without relying on
        // a specific constructor signature.
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        // Read the constant that the implementation is expected to return.
        java.lang.reflect.Field backboneElementField =
                FrameworkTypeLocatorR4.class.getDeclaredField("BACKBONE_ELEMENT");
        backboneElementField.setAccessible(true);
        Object expected = backboneElementField.get(null);

        Object actual = locator.getBackboneElementType();

        // The backbone element type must always be provided ...
        assertNotNull("getBackboneElementType() must not return null", actual);

        // ... and it must be exactly the declared backbone element type.
        assertThat(actual, Matchers.is(Matchers.sameInstance(expected)));
        assertEquals(expected, actual);

        // Repeated invocations are stable and never return a different value.
        assertSame(expected, locator.getBackboneElementType());
        assertSame(locator.getBackboneElementType(), locator.getBackboneElementType());
    }
}
