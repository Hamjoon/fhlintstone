// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getPath()
public class ElementDefinitionAccessorR5_getPath_2_STest {

    @Test
    public void testGetPath() {
        // --- a definition that actually carries a path -------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r5.model.ElementDefinition withPath =
                Mockito.mock(org.hl7.fhir.r5.model.ElementDefinition.class);
        Mockito.when(withPath.getPath()).thenReturn("Patient.name.family");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, withPath);

        Optional<String> result = accessor.getPath();

        assertNotNull("getPath() must never return null, but an Optional", result);
        assertTrue("a definition with a path must yield a present Optional", result.isPresent());
        assertEquals("Patient.name.family", result.get());
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of("Patient.name.family")));

        // --- a definition without any path -------------------------------------
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r5.model.ElementDefinition withoutPath =
                Mockito.mock(org.hl7.fhir.r5.model.ElementDefinition.class);
        Mockito.when(withoutPath.getPath()).thenReturn(null);

        ElementDefinitionAccessorR5 emptyAccessor = new ElementDefinitionAccessorR5(emptyCache, withoutPath);

        Optional<String> emptyResult = emptyAccessor.getPath();

        assertNotNull("getPath() must never return null, but an Optional", emptyResult);
        assertFalse("a missing path must be mapped to an empty Optional", emptyResult.isPresent());
        assertThat(emptyAccessor.getPath(), Matchers.equalTo(Optional.empty()));
    }
}
