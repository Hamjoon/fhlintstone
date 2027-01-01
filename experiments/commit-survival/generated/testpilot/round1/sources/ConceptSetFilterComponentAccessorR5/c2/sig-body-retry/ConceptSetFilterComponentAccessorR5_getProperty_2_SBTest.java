// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR5#getProperty()}.
 *
 * <p>{@code getProperty()} delegates to the wrapped filter component:
 * <ul>
 *   <li>if the filter reports a property ({@code hasProperty() == true}) the value is
 *       wrapped into a present {@link Optional},</li>
 *   <li>otherwise an empty {@link Optional} is returned.</li>
 * </ul>
 */
public class ConceptSetFilterComponentAccessorR5_getProperty_2_SBTest {

    private static final String PROPERTY_VALUE = "http://example.org/fhir/ConceptMap/#some-property";

    @Test
    public void testGetProperty() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying filter does carry a property ------------
        ConceptSetFilterComponent filterWithProperty = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(filterWithProperty.hasProperty()).thenReturn(true);
        Mockito.when(filterWithProperty.getProperty()).thenReturn(PROPERTY_VALUE);

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(filterWithProperty, cache);

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null", property);
        assertTrue("getProperty() must be present when the filter has a property", property.isPresent());
        assertEquals(PROPERTY_VALUE, property.get());
        assertThat(property, Matchers.equalTo(Optional.of(PROPERTY_VALUE)));

        // --- case 2: the underlying filter carries no property --------------
        ConceptSetFilterComponent filterWithoutProperty = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(filterWithoutProperty.hasProperty()).thenReturn(false);

        ConceptSetFilterComponentAccessorR5 emptyAccessor =
                new ConceptSetFilterComponentAccessorR5(filterWithoutProperty, cache);

        Optional<String> emptyProperty = emptyAccessor.getProperty();

        assertNotNull("getProperty() must never return null", emptyProperty);
        assertFalse("getProperty() must be empty when the filter has no property",
                emptyProperty.isPresent());
        assertThat(emptyProperty, Matchers.equalTo(Optional.empty()));
    }
}
