package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4B_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);

        // the accessor takes the cache as first and the structure definition as second argument
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, structureDefinition);

        // Case 1: the structure definition has no snapshot -> Optional.empty()
        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(false);

        Optional<IStructureDefinitionSnapshotComponentAccessor> emptySnapshot = accessor.getSnapshot();

        assertThat(emptySnapshot.isPresent(), Matchers.is(false));
        assertThat(emptySnapshot, Matchers.is(Optional.empty()));

        // Case 2: the structure definition has a snapshot -> accessor delivered by the cache
        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(true);
        Mockito.when(cache.getAccessor(structureDefinition.getSnapshot(),
                IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(expected);

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        assertTrue(snapshot.isPresent());
        assertSame(expected, snapshot.get());

        Mockito.verify(cache).getAccessor(structureDefinition.getSnapshot(),
                IStructureDefinitionSnapshotComponentAccessor.class);
    }
}
