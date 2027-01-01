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
// @Override
//     public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
//         if (this.structureDefinition.hasSnapshot()) {
//             return Optional.of(getCache()
//                     .getAccessor(
//                             this.structureDefinition.getSnapshot(),
//                             IStructureDefinitionSnapshotComponentAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4B_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        // given
        StructureDefinition structureDefinition = new StructureDefinition();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(structureDefinition, cache);

        // when / then: no snapshot element is present -> empty optional
        assertFalse("freshly created structure definition must not have a snapshot",
                structureDefinition.hasSnapshot());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotWithoutSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", snapshotWithoutSnapshot);
        assertThat(snapshotWithoutSnapshot, Matchers.is(Matchers.<IStructureDefinitionSnapshotComponentAccessor>empty()));
        assertFalse(snapshotWithoutSnapshot.isPresent());
        Mockito.verifyNoMoreInteractions(cache);

        // given: a snapshot element is added afterwards
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);
        assertTrue("structure definition must have a snapshot now",
                structureDefinition.hasSnapshot());

        IStructureDefinitionSnapshotComponentAccessor expectedAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expectedAccessor);

        // when
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotWithSnapshot =
                accessor.getSnapshot();

        // then
        assertNotNull("getSnapshot() must never return null", snapshotWithSnapshot);
        assertTrue("snapshot accessor must be present", snapshotWithSnapshot.isPresent());
        assertThat(snapshotWithSnapshot, Matchers.is(Optional.of(expectedAccessor)));
        assertEquals(expectedAccessor, snapshotWithSnapshot.get());
        assertSame(expectedAccessor, snapshotWithSnapshot.get());
        assertThat(snapshotWithSnapshot.get(),
                Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));

        Mockito.verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
