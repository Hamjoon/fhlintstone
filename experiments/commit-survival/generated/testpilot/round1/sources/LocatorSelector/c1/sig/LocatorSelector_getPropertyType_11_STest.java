// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPropertyType()
public class LocatorSelector_getPropertyType_11_STest {

    /**
     * Verifies that {@link LocatorSelector#getPropertyType()} resolves the property
     * (primitive) type of the selected element definition.
     *
     * <p>The selector is built from a mocked {@link IContextProvider} (which supplies the
     * FHIR version information) and a mocked {@link IElementDefinitionAccessor} which
     * reports the type of the element that is currently selected.</p>
     */
    @Test
    public void testGetPropertyType() throws UnsupportedFHIRVersionException {
        // given
        final String expectedPropertyType = "string";

        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor elementDefinition = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(elementDefinition.getType()).thenReturn(expectedPropertyType);

        LocatorSelector selector = new LocatorSelector(contextProvider, elementDefinition);

        // when
        String propertyType = selector.getPropertyType();

        // then
        assertThat(propertyType, Matchers.notNullValue());
        assertThat(propertyType, Matchers.equalTo(expectedPropertyType));
        assertThat(propertyType, Matchers.equalTo(elementDefinition.getType()));

        // the selector must not change its answer for repeated calls
        assertThat(selector.getPropertyType(), Matchers.equalTo(expectedPropertyType));
    }
}
