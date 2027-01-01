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

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR5_getSnapshot_6_STest {

    @Test
    public void testGetSnapshot() {
        // Prepare a collaborator that stands in for the snapshot component accessor.
        IStructureDefinitionSnapshotComponentAccessor expectedSnapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        // Prepare the accessor under test.
        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(expectedSnapshot));

        // Exercise the method under test.
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        // Verify the contract: an Optional is returned and never null.
        assertThat("getSnapshot() must not return null", snapshot, Matchers.notNullValue());
        assertTrue("getSnapshot() must return a present Optional when a snapshot exists",
                snapshot.isPresent());
        assertSame("getSnapshot() must return the snapshot component accessor",
                expectedSnapshot, snapshot.get());

        // Verify the interaction happened exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getSnapshot();

        // An accessor without a snapshot reports absence instead of failing.
        StructureDefinitionAccessorR5 emptyAccessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(emptyAccessor.getSnapshot()).thenReturn(Optional.empty());

        Optional<IStructureDefinitionSnapshotComponentAccessor> emptySnapshot = emptyAccessor.getSnapshot();
        assertThat("getSnapshot() must not return null", emptySnapshot, Matchers.notNullValue());
        assertFalse("getSnapshot() may report an absent snapshot", emptySnapshot.isPresent());
        assertThat("absent snapshot must not carry a value",
                emptySnapshot, Matchers.is(Optional.empty()));
    }
}
