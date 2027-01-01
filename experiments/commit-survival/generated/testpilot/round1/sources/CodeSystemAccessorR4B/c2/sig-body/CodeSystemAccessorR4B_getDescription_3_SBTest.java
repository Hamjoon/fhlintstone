// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR4B_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying CodeSystem carries a description ---
        final CodeSystem describedCodeSystem = Mockito.mock(CodeSystem.class);
        Mockito.when(describedCodeSystem.hasDescription()).thenReturn(true);
        Mockito.when(describedCodeSystem.getDescription()).thenReturn("A code system used for testing.");

        final CodeSystemAccessorR4B describedAccessor = new CodeSystemAccessorR4B(cache, describedCodeSystem);

        final Optional<String> description = describedAccessor.getDescription();

        assertNotNull(description);
        assertTrue(description.isPresent());
        assertEquals("A code system used for testing.", description.get());
        assertThat(description, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.of("A code system used for testing."))));

        // --- case 2: the underlying CodeSystem has no description ---
        final CodeSystem bareCodeSystem = Mockito.mock(CodeSystem.class);
        Mockito.when(bareCodeSystem.hasDescription()).thenReturn(false);

        final CodeSystemAccessorR4B bareAccessor = new CodeSystemAccessorR4B(cache, bareCodeSystem);

        final Optional<String> emptyDescription = bareAccessor.getDescription();

        assertNotNull(emptyDescription);
        assertThat(emptyDescription, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.empty())));
        assertFalse(emptyDescription.isPresent());
    }
}
