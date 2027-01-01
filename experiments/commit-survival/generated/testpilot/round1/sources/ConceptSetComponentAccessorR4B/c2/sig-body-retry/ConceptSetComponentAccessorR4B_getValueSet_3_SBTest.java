package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

public class ConceptSetComponentAccessorR4B_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        // The wrapped R4B component (mocked: its value-set collection defaults to an empty list)
        org.hl7.fhir.r4b.model.ConceptSet.Component component =
                Mockito.mock(org.hl7.fhir.r4b.model.ConceptSet.Component.class);

        // The cache used to resolve/access-wrap every canonical type of the value set
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        // Do not reference the concrete element type explicitly - only the list contract matters here
        List<?> valueSets = accessor.getValueSet();

        // getValueSet() always returns an (immutable) list, never null
        assertThat("getValueSet() must never return null", valueSets, Matchers.notNullValue());

        // A component without any value set results in an empty accessor list
        assertTrue("A component without value sets must yield an empty list", valueSets.isEmpty());
        assertEquals("Unexpected number of value set accessors", 0, valueSets.size());
    }
}
