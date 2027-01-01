// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        IStructureDefinition structureDefinition = Mockito.mock(IStructureDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, cache);

        // --- case 1: the structure definition carries no snapshot -------------------
        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(false);

        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithoutSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", resultWithoutSnapshot);
        assertFalse("getSnapshot() must be empty without a snapshot",
                resultWithoutSnapshot.isPresent());
        assertThat(resultWithoutSnapshot,
                Matchers.equalTo(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));

        // --- case 2: the structure definition carries a snapshot --------------------
        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(true);
        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);

        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", resultWithSnapshot);
        assertTrue("getSnapshot() must be present when a snapshot exists",
                resultWithSnapshot.isPresent());
        assertThat(resultWithSnapshot.get(), Matchers.sameInstance(snapshotAccessor));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }
}
