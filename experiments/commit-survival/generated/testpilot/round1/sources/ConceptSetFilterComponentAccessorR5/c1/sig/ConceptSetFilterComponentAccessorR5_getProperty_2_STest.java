// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR5_getProperty_2_STest {

    @Test
    public void testGetProperty() {
        // mock the FHIR element the accessor delegates to
        org.hl7.fhir.r5.model.ConceptMap.ConceptSetFilterComponent element =
                Mockito.mock(org.hl7.fhir.r5.model.ConceptMap.ConceptSetFilterComponent.class);
        Mockito.when(element.getValue()).thenReturn("property-value");

        // mock the cache that is handed to the accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(element, cache);

        assertThat(accessor.getProperty(), Matchers.is(Matchers.equalTo(Optional.of("property-value"))));
    }
}
