package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR4B#getProperty()}.
 */
public class ConceptSetFilterComponentAccessorR4B_getProperty_2_STest {

    @Test
    public void testGetProperty() {
        final String expectedProperty = "http://example.org/fhir/StructureDefinition/concept-set-filter-property";

        // --- case 1: the underlying component carries a property -------------------
        ConceptSetFilterComponent component = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(component.getProperty()).thenReturn(expectedProperty);

        ConceptSetFilterComponentAccessorR4B accessor = new ConceptSetFilterComponentAccessorR4B(component);

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional", property);
        assertTrue("the configured property must be reported as present", property.isPresent());
        assertEquals("the accessor must return the property of the underlying component",
                expectedProperty, property.get());

        // --- case 2: the underlying component has no property ----------------------
        ConceptSetFilterComponent emptyComponent = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(emptyComponent.getProperty()).thenReturn(null);

        ConceptSetFilterComponentAccessorR4B emptyAccessor =
                new ConceptSetFilterComponentAccessorR4B(emptyComponent);

        Optional<String> emptyProperty = emptyAccessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional", emptyProperty);
        assertFalse("a missing property must be represented by an empty Optional",
                emptyProperty.isPresent());
    }
}
