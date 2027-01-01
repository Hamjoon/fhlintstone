// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementDefinitionAccessorR4_getId_1_SBUTest {

    @Test
    public void testGetId() {
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ElementDefinition carries an id ---
        final String expectedId = "StructureDefinition.snapshot.element[0]";

        final ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasId()).thenReturn(true);
        Mockito.when(elementDefinition.getId()).thenReturn(expectedId);

        final ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(elementDefinition, accessorCache);

        final Optional<String> result = accessor.getId();

        assertTrue("getId() must return an existing Optional", result.isPresent());
        assertEquals(expectedId, result.get());
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(expectedId)));

        // --- case 2: the wrapped ElementDefinition has no id ---
        final ElementDefinition elementDefinitionWithoutId = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithoutId.hasId()).thenReturn(false);

        final ElementDefinitionAccessorR4 accessorWithoutId =
                new ElementDefinitionAccessorR4(elementDefinitionWithoutId, accessorCache);

        assertThat(accessorWithoutId.getId(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(accessorWithoutId.getId().isPresent());
    }
}
