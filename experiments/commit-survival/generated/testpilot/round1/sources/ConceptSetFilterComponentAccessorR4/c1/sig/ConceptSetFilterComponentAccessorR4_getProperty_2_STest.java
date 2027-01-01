// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR4_getProperty_2_STest {

    private static final String TEST_PROPERTY = "test-property";

    @Test
    public void testGetProperty() {
        // given
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setProperty(TEST_PROPERTY);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(component, accessorCache);

        // when
        Optional<String> property = accessor.getProperty();

        // then
        assertNotNull("getProperty() must never return null.", property);
        assertTrue("The configured property should be returned.", property.isPresent());
        assertEquals(TEST_PROPERTY, property.get());

        // the accessor stays consistent for repeated calls
        assertThat(accessor.getProperty(), Matchers.equalTo(Optional.of(TEST_PROPERTY)));
    }
}
