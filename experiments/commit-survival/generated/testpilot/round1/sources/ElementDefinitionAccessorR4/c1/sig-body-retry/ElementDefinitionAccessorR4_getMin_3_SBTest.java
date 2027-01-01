package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.ElementDefinition;
import java.util.Optional;

public class ElementDefinitionAccessorR4_getMin_3_SBTest {

    @Test
    public void testGetMin() {
        // Case 1: min is present
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(3);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        assertEquals(Optional.of(3), accessor.getMin());

        // Case 2: min is absent
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        ElementDefinition emptyDefinition = new ElementDefinition();
        ElementDefinitionAccessorR4 emptyAccessor = new ElementDefinitionAccessorR4(emptyCache, emptyDefinition);
        assertFalse(emptyAccessor.getMin().isPresent());
    }
}
