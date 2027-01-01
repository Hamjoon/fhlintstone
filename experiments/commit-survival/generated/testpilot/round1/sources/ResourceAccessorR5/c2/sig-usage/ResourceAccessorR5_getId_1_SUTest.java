// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ResourceAccessorR5_getId_1_SUTest {

    @Test
    public void testGetId() {
        // --- case 1: the accessed resource carries an identifier -------------------
        final ResourceAccessorR5 accessorWithId = Mockito.mock(ResourceAccessorR5.class);
        Mockito.when(accessorWithId.getId())
                .thenReturn(Optional.of("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e"));

        final Optional<String> id = accessorWithId.getId();

        assertNotNull("getId() must never return null, but an Optional", id);
        assertTrue("an identified resource must deliver its id", id.isPresent());
        assertEquals("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e", id.get());
        assertThat(id.get(), Matchers.equalTo("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e"));

        // --- case 2: the accessed resource has no identifier -----------------------
        final ResourceAccessorR5 accessorWithoutId = Mockito.mock(ResourceAccessorR5.class);
        Mockito.when(accessorWithoutId.getId()).thenReturn(Optional.empty());

        final Optional<String> missingId = accessorWithoutId.getId();

        assertNotNull("getId() must never return null, but an Optional", missingId);
        assertFalse("a resource without an id must be reported as an empty Optional",
                missingId.isPresent());

        // --- the accessor was asked for its id exactly once per instance -----------
        Mockito.verify(accessorWithId, Mockito.times(1)).getId();
        Mockito.verify(accessorWithoutId, Mockito.times(1)).getId();
        Mockito.verifyNoMoreInteractions(accessorWithId, accessorWithoutId);
    }
}
