package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class ElementDefinitionAccessorR4_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        IAccessorCache accessorCache = mock(IAccessorCache.class);

        // --- case 1: the wrapped element definition does have a path ---
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name.given");

        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(accessorCache, elementDefinition);

        Optional<String> path = accessor.getPath();

        assertTrue("getPath() must return a value when the element definition has a path.",
                path.isPresent());
        assertThat(path.get(), is("Patient.name.given"));

        // --- case 2: the wrapped element definition has no path ---
        ElementDefinition elementDefinitionWithoutPath = new ElementDefinition();

        ElementDefinitionAccessorR4 accessorWithoutPath =
                new ElementDefinitionAccessorR4(accessorCache, elementDefinitionWithoutPath);

        Optional<String> emptyPath = accessorWithoutPath.getPath();

        assertFalse("getPath() must return an empty Optional when the element definition has no path.",
                emptyPath.isPresent());
        assertEquals(Optional.empty(), emptyPath);
    }
}
