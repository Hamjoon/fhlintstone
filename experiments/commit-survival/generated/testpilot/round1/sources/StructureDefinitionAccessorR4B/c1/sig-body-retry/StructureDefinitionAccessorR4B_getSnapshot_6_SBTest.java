// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4B_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        // given
        StructureDefinition structureDefinition =
                Mockito.mock(StructureDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, structureDefinition);

        // ---- case 1: no snapshot element is present -> empty optional ----
        assertFalse("a structure definition without a snapshot must report hasSnapshot() == false",
                structureDefinition.hasSnapshot());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotWithoutSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", snapshotWithoutSnapshot);
        assertThat("getSnapshot() must return an empty optional",
                snapshotWithoutSnapshot.isPresent(), Matchers.is(false));
        assertEquals("getSnapshot() must return Optional.empty()",
                Optional.empty(), snapshotWithoutSnapshot);
        assertFalse(snapshotWithoutSnapshot.isPresent());

        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));

        // ---- case 2: a snapshot element is present -> the component accessor is delivered ----
        IStructureDefinitionSnapshotComponentAccessor expectedAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(true);
        Object snapshot = structureDefinition.getSnapshot();
        assertNotNull("the structure definition must deliver a snapshot element", snapshot);

        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        // when
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotWithSnapshot =
                accessor.getSnapshot();

        // then
        assertNotNull("getSnapshot() must never return null", snapshotWithSnapshot);
        assertTrue("the snapshot accessor must be present", snapshotWithSnapshot.isPresent());
        assertEquals(expectedAccessor, snapshotWithSnapshot.get());
        assertSame(expectedAccessor, snapshotWithSnapshot.get());
        assertThat(snapshotWithSnapshot.get(),
                Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));

        Mockito.verify(cache).getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
