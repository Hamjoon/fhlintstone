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
// public TypeName getPropertyType()
public class FrameworkTypeLocatorR4_getPropertyType_9_STest {

    @Test
    public void testGetPropertyType() {
        // Arrange: the locator needs a context provider to resolve the property type.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // Act
        Object propertyType = typeLocator.getPropertyType();

        // Assert: the locator must deliver a resolved type for the property.
        assertNotNull("getPropertyType() must not return null", propertyType);
        assertThat(propertyType, Matchers.not(Matchers.nullValue()));
    }
}
