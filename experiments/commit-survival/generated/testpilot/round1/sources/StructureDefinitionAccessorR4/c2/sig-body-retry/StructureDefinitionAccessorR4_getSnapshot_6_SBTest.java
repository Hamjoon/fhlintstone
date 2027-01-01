package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IStructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IStructureDefinition structureDefinition = Mockito.mock(IStructureDefinition.class);
        final IStructureDefinitionSnapshotComponentAccessor snapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        // --- case 1: the structure definition carries no snapshot -------------------
        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(false);

        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        final Optional<IStructureDefinitionSnapshotComponentAccessor> withoutSnapshot =
                accessor.getSnapshot();

        assertThat(withoutSnapshot, Matchers.is(Matchers.notNullValue()));
        assertFalse("expected an empty optional when no snapshot exists",
                withoutSnapshot.isPresent());
        assertEquals(Optional.empty(), withoutSnapshot);
        // the cache must never be touched in this case
        Mockito.verifyNoMoreInteractions(cache);

        // --- case 2: the structure definition carries a snapshot --------------------
        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(true);
        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class)))
                .thenReturn(snapshotAccessor);

        final Optional<IStructureDefinitionSnapshotComponentAccessor> withSnapshot =
                accessor.getSnapshot();

        assertThat(withSnapshot, Matchers.is(Matchers.notNullValue()));
        assertTrue("expected a present optional when a snapshot exists",
                withSnapshot.isPresent());
        assertSame("the accessor from the cache must be returned",
                snapshotAccessor, withSnapshot.get());
        Mockito.verify(cache).getAccessor(Mockito.any(),
                Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }
}
