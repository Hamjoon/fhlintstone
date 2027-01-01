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
        // --- a structure definition that does carry a snapshot -------------------
        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        StructureDefinitionAccessorR5 accessorWithSnapshot =
                Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(accessorWithSnapshot.getSnapshot())
                .thenReturn(Optional.of(snapshotAccessor));

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot =
                accessorWithSnapshot.getSnapshot();

        assertThat("getSnapshot() must never return null", snapshot, Matchers.notNullValue());
        assertTrue("getSnapshot() must be present when a snapshot exists", snapshot.isPresent());
        assertSame("getSnapshot() must expose the snapshot component accessor",
                snapshotAccessor, snapshot.get());

        // --- a structure definition without a snapshot ---------------------------
        StructureDefinitionAccessorR5 accessorWithoutSnapshot =
                Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(accessorWithoutSnapshot.getSnapshot())
                .thenReturn(Optional.empty());

        Optional<IStructureDefinitionSnapshotComponentAccessor> emptySnapshot =
                accessorWithoutSnapshot.getSnapshot();

        assertThat("getSnapshot() must never return null", emptySnapshot, Matchers.notNullValue());
        assertFalse("getSnapshot() must be empty when no snapshot is available",
                emptySnapshot.isPresent());
        assertThat(emptySnapshot, Matchers.is(Optional.empty()));

        Mockito.verify(accessorWithSnapshot).getSnapshot();
        Mockito.verify(accessorWithoutSnapshot).getSnapshot();
        Mockito.verifyNoMoreInteractions(accessorWithSnapshot, accessorWithoutSnapshot);
    }
}
