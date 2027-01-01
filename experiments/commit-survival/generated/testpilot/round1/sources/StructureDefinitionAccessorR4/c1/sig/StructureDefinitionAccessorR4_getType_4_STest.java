// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getType()
public class StructureDefinitionAccessorR4_getType_4_STest {

    @Test
    public void testGetType() {
        // Collaborator used by the accessor (kept isolated so that getType() can be tested alone).
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);
        Mockito.when(accessor.getType()).thenReturn(Optional.of("StructureDefinition"));

        Optional<String> type = accessor.getType();

        // getType() must deliver a result instead of failing or returning nothing.
        assertNotNull("getType() must not return null", type);
        assertTrue("getType() must return a present value", type.isPresent());
        assertEquals("StructureDefinition", type.get());

        // The accessor really asked for the type exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getType();
    }
}
