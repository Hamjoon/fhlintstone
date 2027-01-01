// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getDefinition()
public class ElementDefinitionAccessorR5_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped element carries a definition -------------------
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setDefinition("Name of a patient (a human being).");

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, accessorCache);

        Optional<String> definition = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", definition);
        assertTrue("definition must be present", definition.isPresent());
        assertEquals("Name of a patient (a human being).", definition.get());
        assertThat(definition, is(Optional.of("Name of a patient (a human being).")));

        // --- case 2: the wrapped element has no definition ----------------------
        ElementDefinition withoutDefinition = new ElementDefinition();
        withoutDefinition.setPath("Patient.name");

        ElementDefinitionAccessorR5 emptyAccessor =
                new ElementDefinitionAccessorR5(withoutDefinition, accessorCache);

        Optional<String> emptyDefinition = emptyAccessor.getDefinition();

        assertNotNull("getDefinition() must never return null", emptyDefinition);
        assertFalse("an unset definition must result in an empty Optional",
                emptyDefinition.isPresent());
        assertThat(emptyDefinition, is(Optional.empty()));
    }
}
