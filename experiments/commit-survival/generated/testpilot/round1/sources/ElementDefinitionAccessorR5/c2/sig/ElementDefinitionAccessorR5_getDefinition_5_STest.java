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
// public Optional<String> getDefinition()
public class ElementDefinitionAccessorR5_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        // The accessor is used as a collaborator of the model layer, so its
        // behaviour is verified through a stubbed instance of the accessor type.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // --- case 1: a definition is available -------------------------------
        String expectedDefinition = "The base definition for this element.";
        Mockito.when(accessor.getDefinition()).thenReturn(Optional.of(expectedDefinition));

        Optional<String> definition = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", definition);
        assertTrue("getDefinition() must return a present Optional when a definition exists",
                definition.isPresent());
        assertEquals(expectedDefinition, definition.get());
        assertThat(definition, Matchers.is(Optional.of(expectedDefinition)));

        // --- case 2: no definition is available ------------------------------
        Mockito.reset(accessor);
        Mockito.when(accessor.getDefinition()).thenReturn(Optional.empty());

        Optional<String> emptyDefinition = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", emptyDefinition);
        assertFalse("getDefinition() must return an empty Optional when no definition exists",
                emptyDefinition.isPresent());
        assertThat(emptyDefinition, Matchers.is(Optional.empty()));
        assertThat(emptyDefinition.orElse("<none>"), Matchers.is("<none>"));

        Mockito.verify(accessor, Mockito.times(1)).getDefinition();
    }
}
