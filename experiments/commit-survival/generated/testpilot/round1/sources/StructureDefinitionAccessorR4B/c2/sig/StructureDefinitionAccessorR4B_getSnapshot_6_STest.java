// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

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
        resource.setKind(StructureDefinition.StructureDefinitionKind.COMPLEX_TYPE);
        resource.setType("Base");

        // ... that carries a snapshot, so that a snapshot component accessor can be exposed.
        StructureDefinition.SnapshotComponent snapshotComponent =
                new StructureDefinition.SnapshotComponent();
        resource.setSnapshot(snapshotComponent);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(resource, cache);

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
