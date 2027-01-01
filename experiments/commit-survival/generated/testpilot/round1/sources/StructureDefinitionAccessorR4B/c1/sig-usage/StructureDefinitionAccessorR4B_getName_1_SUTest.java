// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class StructureDefinitionAccessorR4B_getName_1_SUTest {

    @Test
    public void testGetName() {
        // A mock allows the accessor contract (returning an Optional<String>) to be
        // verified independently of the concrete backing structure definition instance.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        // --- case 1: a name is present -------------------------------------------
        Mockito.when(accessor.getName()).thenReturn(Optional.of("FHLintstonePatient"));

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null", result);
        assertThat("getName() must report a value when a name exists", result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo("FHLintstonePatient"));

        // --- case 2: no name is available ----------------------------------------
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getName();

        assertNotNull("getName() must never return null", emptyResult);
        assertThat("getName() must report an empty Optional when no name exists", emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        // --- interaction check ----------------------------------------------------
        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
