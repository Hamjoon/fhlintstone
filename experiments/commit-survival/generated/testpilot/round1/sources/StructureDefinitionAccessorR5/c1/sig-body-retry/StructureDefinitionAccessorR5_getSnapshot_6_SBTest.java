// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;

import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.StructureDefinition;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getSnapshot_6_SBTest {

    @Test
    public void testGetSnapshot() {
        // given
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        // when / then: no snapshot present -> Optional.empty()
        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(false);

        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithoutSnapshot =
                accessor.getSnapshot();

        assertNotNull("getSnapshot() must never return null", resultWithoutSnapshot);
        assertFalse("getSnapshot() must be empty if the structure definition has no snapshot",
                resultWithoutSnapshot.isPresent());
        assertThat(resultWithoutSnapshot, Matchers.equalTo(Optional.empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(Element.class),
                        Mockito.eq(IStructureDefinitionSnapshotComponentAccessor.class));

        // given: a snapshot is present
        StructureDefinition.StructureDefinitionSnapshotComponent snapshotElement =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        IStructureDefinitionSnapshotComponentAccessor expectedSnapshotAccessor =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        Mockito.when(structureDefinition.hasSnapshot()).thenReturn(true);
        Mockito.when(structureDefinition.getSnapshot()).thenReturn(snapshotElement);
        Mockito.when(cache.getAccessor(snapshotElement,
                IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(expectedSnapshotAccessor);

        // when
        Optional<IStructureDefinitionSnapshotComponentAccessor> resultWithSnapshot =
                accessor.getSnapshot();

        // then
        assertNotNull("getSnapshot() must never return null", resultWithSnapshot);
        assertTrue("getSnapshot() must be present if the structure definition has a snapshot",
                resultWithSnapshot.isPresent());
        assertThat(resultWithSnapshot.get(), Matchers.sameInstance(expectedSnapshotAccessor));
        Mockito.verify(cache)
                .getAccessor(snapshotElement, IStructureDefinitionSnapshotComponentAccessor.class);
    }
}
