// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR5_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // --- case 1: the code system carries a description -------------------
        CodeSystem codeSystem = Mockito.mock(CodeSystem.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Mockito.when(codeSystem.hasDescription()).thenReturn(true);
        Mockito.when(codeSystem.getDescription()).thenReturn("A short description of the code system.");

        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(codeSystem, cache);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("getDescription() must be present when the code system has a description",
                description.isPresent());
        assertEquals("A short description of the code system.", description.get());
        assertThat(accessor.getDescription(), Matchers.is(Optional.of("A short description of the code system.")));

        // --- case 2: the code system has no description ----------------------
        CodeSystem emptyCodeSystem = Mockito.mock(CodeSystem.class);
        Mockito.when(emptyCodeSystem.hasDescription()).thenReturn(false);

        CodeSystemAccessorR5 emptyAccessor = new CodeSystemAccessorR5(emptyCodeSystem, cache);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("getDescription() must be empty when the code system has no description",
                emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.is(Optional.empty()));
        assertEquals(Optional.empty(), emptyDescription);
    }
}
