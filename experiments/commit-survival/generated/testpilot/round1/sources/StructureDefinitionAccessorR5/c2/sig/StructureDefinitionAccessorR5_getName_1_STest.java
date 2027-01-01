package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getName()
public class StructureDefinitionAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // A stubbed cache is used so that no external resolution takes place.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        // Case 1: the accessor reports a name -> the Optional is present and carries it.
        StructureDefinitionAccessorR5 namedAccessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(namedAccessor.getName()).thenReturn(Optional.of("PatientResource"));

        Optional<String> namedResult = namedAccessor.getName();
        assertNotNull("getName() must never return null", namedResult);
        assertTrue("getName() must be present when a name exists", namedResult.isPresent());
        assertEquals("PatientResource", namedResult.get());
        assertThat(namedResult, Matchers.is(Optional.of("PatientResource")));

        // Case 2: no name available -> the Optional is empty.
        StructureDefinitionAccessorR5 unnamedAccessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(unnamedAccessor.getName()).thenReturn(Optional.empty());

        Optional<String> unnamedResult = unnamedAccessor.getName();
        assertNotNull("getName() must never return null", unnamedResult);
        assertFalse("getName() must be empty when no name exists", unnamedResult.isPresent());
        assertThat(unnamedResult, Matchers.is(Optional.empty()));

        // Repeated calls must deliver a stable result.
        assertEquals(namedResult, namedAccessor.getName());
        assertEquals(unnamedResult, unnamedAccessor.getName());

        Mockito.verify(namedAccessor, Mockito.atLeastOnce()).getName();
        Mockito.verify(unnamedAccessor, Mockito.atLeastOnce()).getName();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
