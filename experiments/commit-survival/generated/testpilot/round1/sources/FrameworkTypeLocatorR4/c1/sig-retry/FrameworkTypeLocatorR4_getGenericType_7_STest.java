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
// public TypeName getGenericType()
public class FrameworkTypeLocatorR4_getGenericType_7_STest {

    @Test
    public void testGetGenericType() {
        // Mock the surrounding process context, the locator only needs it for its
        // framework/model dependent lookups.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // The result is kept as Object so that the concrete TypeName type does not
        // have to be referenced here.
        Object genericType = typeLocator.getGenericType();

        assertNotNull("getGenericType() must deliver a type", genericType);

        // A second invocation builds a fresh model instance, therefore identity (and
        // even value equality) is not guaranteed - only the kind of delivered type is
        // stable across calls.
        Object genericTypeAgain = typeLocator.getGenericType();

        assertNotNull("getGenericType() must deliver a type on every call", genericTypeAgain);
        assertEquals("getGenericType() must always deliver the same kind of type",
                genericType.getClass(), genericTypeAgain.getClass());
    }
}
