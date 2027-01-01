// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getShort()
public class ElementDefinitionAccessorR4B_getShort_6_STest {

    private static final String SHORT_VALUE =
            "Unique id for the element within a resource (for internal references).";

    @Test
    public void testGetShort() {
        // given
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final org.hl7.fhir.r4b.model.ElementDefinition elementDefinition =
                new org.hl7.fhir.r4b.model.ElementDefinition();
        elementDefinition.setShort(SHORT_VALUE);

        // the accessor takes the cache first and the element second
        final ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(cache, elementDefinition);

        // when
        final java.util.Optional<String> shortValue = accessor.getShort();

        // then
        assertThat(shortValue, Matchers.equalTo(java.util.Optional.of(SHORT_VALUE)));
        assertEquals(SHORT_VALUE, shortValue.get());

        // an element that carries no 'short' value is reported as an empty Optional
        final ElementDefinitionAccessorR4B emptyAccessor =
                new ElementDefinitionAccessorR4B(cache, new org.hl7.fhir.r4b.model.ElementDefinition());
        assertThat(emptyAccessor.getShort(), Matchers.equalTo(java.util.Optional.<String>empty()));
    }
}
