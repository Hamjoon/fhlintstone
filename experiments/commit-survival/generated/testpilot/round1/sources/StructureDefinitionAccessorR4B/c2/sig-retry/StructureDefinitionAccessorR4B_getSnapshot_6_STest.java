// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4.model.Snapshot;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4B_getSnapshot_6_STest {

    @Test
    public void testGetSnapshot() {
        // The accessor needs a cache in order to hand out (cached) component accessors.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build a minimal, structurally valid R4 StructureDefinition ...
        StructureDefinition resource = new StructureDefinition();
        resource.setId("structuredefinition-getsnapshot-test");
        resource.setUrl("http://hl7.org/fhir/StructureDefinition/getsnapshot-test");
        resource.setName("GetSnapshotTest");
        resource.setKind(StructureDefinition.StructureDefinitionKind.COMPLEXTYPE);
        resource.setType("Base");

        // ... that carries a snapshot, so that a snapshot component accessor can be exposed.
        Snapshot snapshotComponent = new Snapshot();
        snapshotComponent.setUrl("http://hl7.org/fhir/StructureDefinition/getsnapshot-test");

        List<Snapshot> snapshots = new ArrayList<>();
        snapshots.add(snapshotComponent);
        resource.setSnapshot(snapshots);

        // The accessor takes the cache first and the resource second.
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(cache, resource);

        // Exercise the method under test.
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        // The contract is an Optional that is never null ...
        assertThat("getSnapshot() must never return null", snapshot, Matchers.notNullValue());

        // ... and it must be populated as soon as the resource provides a snapshot.
        assertTrue("A StructureDefinition with a snapshot must expose a snapshot accessor",
                snapshot.isPresent());

        // ... exposing a usable (non null) component accessor.
        IStructureDefinitionSnapshotComponentAccessor snapshotAccessor = snapshot.get();
        assertNotNull("The snapshot accessor must not be null", snapshotAccessor);

        // Repeated calls must stay stable (no side effects on the cache/resource).
        assertThat(accessor.getSnapshot(), Matchers.equalTo(snapshot));
    }
}
