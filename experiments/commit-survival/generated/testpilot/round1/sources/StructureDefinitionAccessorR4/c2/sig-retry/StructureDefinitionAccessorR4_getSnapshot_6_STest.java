// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4_getSnapshot_6_STest {

    @Test
    public void testGetSnapshot() {
        // given a structure definition that carries a snapshot component
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-patient");
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/test-patient");
        structureDefinition.setType("Patient");

        // the snapshot of a StructureDefinition is a list of SnapshotElementComponents
        final StructureDefinition.SnapshotElementComponent snapshotComponent =
                new StructureDefinition.SnapshotElementComponent();
        structureDefinition.addSnapshot(snapshotComponent);

        assertFalse("the structure definition must carry a snapshot component",
                structureDefinition.getSnapshot().isEmpty());

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the cache is the first constructor argument, the resource the second one
        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        // when
        final Optional<?> snapshotAccessor = accessor.getSnapshot();

        // then the snapshot of the resource is exposed as an accessor
        assertNotNull("getSnapshot() must never return null", snapshotAccessor);
        assertThat("the snapshot accessor must be present",
                snapshotAccessor.isPresent(), Matchers.is(true));
        assertThat("the returned snapshot accessor must not be null",
                snapshotAccessor.get(), Matchers.notNullValue());
    }
}
