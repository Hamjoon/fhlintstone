package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptSetFilterComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4B_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String expectedValue = "urn:oid:2.16.840.1.113883.3.1937.1.77";

        // the wrapped model component delivers the raw value
        ConceptSetFilterComponent component = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(component.getValue()).thenReturn(expectedValue);

        // the accessor needs a cache for resolving/reusing lookups
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(component, accessorCache);

        // the value is wrapped into an Optional and handed out unchanged
        assertThat(accessor.getValue().orElse(null), Matchers.equalTo(expectedValue));
        assertTrue(accessor.getValue().isPresent());

        // a component without a value results in an empty Optional
        ConceptSetFilterComponent emptyComponent = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(emptyComponent.getValue()).thenReturn(null);

        ConceptSetFilterComponentAccessorR4B emptyAccessor =
                new ConceptSetFilterComponentAccessorR4B(emptyComponent, accessorCache);

        assertFalse(emptyAccessor.getValue().isPresent());
        assertThat(emptyAccessor.getValue().orElse(null), Matchers.nullValue());
    }
}
