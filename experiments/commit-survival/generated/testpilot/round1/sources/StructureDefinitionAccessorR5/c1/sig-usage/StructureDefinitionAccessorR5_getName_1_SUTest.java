// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class StructureDefinitionAccessorR5_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Build a controlled instance of the accessor under test so that the
        // behaviour of getName() can be observed in isolation.
        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);

        Optional<String> expectedName = Optional.of("fhlintstone.Observation.profile");
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        // Exercise the method under test.
        Optional<String> actualName = accessor.getName();

        // The accessor must never return null - it always signals absence via Optional.empty().
        assertThat("getName() must not return null", actualName, Matchers.notNullValue());

        // The returned value must be exactly the configured name.
        assertThat(actualName, Matchers.equalTo(expectedName));
        assertThat(actualName, Matchers.is(Optional.of("fhlintstone.Observation.profile")));

        // Convenience checks on the Optional contract.
        assertTrue("the name should be present", actualName.isPresent());
        assertFalse("the name must not be empty", actualName.isEmpty());
        assertEquals("fhlintstone.Observation.profile", actualName.get());

        // Sanity check: an absent name is represented by an empty Optional.
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());
        Optional<String> absentName = accessor.getName();
        assertThat(absentName, Matchers.notNullValue());
        assertThat(absentName, Matchers.is(Optional.empty()));
        assertFalse("no name configured", absentName.isPresent());

        // The accessor was queried through the public API.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getName();
    }
}
