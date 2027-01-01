// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the structure definition carries no snapshot -------------------
        StructureDefinition withoutSnapshot = new StructureDefinition();
        StructureDefinitionAccessorR5 accessorWithoutSnapshot =
                new StructureDefinitionAccessorR5(cache, withoutSnapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> emptyResult =
                accessorWithoutSnapshot.getSnapshot();

        assertThat(emptyResult,
                Matchers.equalTo(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));

        // --- Case 2: the structure definition carries a snapshot --------------------
        StructureDefinition withSnapshot =
                Mockito.mock(StructureDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(withSnapshot.hasSnapshot()).thenReturn(true);

        IStructureDefinitionSnapshotComponentAccessor expectedAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                        .thenReturn(expectedAccessor);

        StructureDefinitionAccessorR5 accessorWithSnapshot =
                new StructureDefinitionAccessorR5(cache, withSnapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result =
                accessorWithSnapshot.getSnapshot();

        assertTrue("A snapshot accessor is expected when a snapshot is present.", result.isPresent());
        assertSame("The snapshot accessor must be taken from the accessor cache.",
                expectedAccessor, result.get());
    }
}
