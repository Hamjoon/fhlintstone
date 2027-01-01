// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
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

        final StructureDefinition.SnapshotComponent snapshotComponent =
                new StructureDefinition.SnapshotComponent();
        snapshotComponent.setElement(new Element());
        structureDefinition.setSnapshot(snapshotComponent);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, cache);

        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotAccessor =
                accessor.getSnapshot();

        // then the snapshot of the resource is exposed as an accessor
        assertNotNull("getSnapshot() must never return null", snapshotAccessor);
        assertThat("the snapshot accessor must be present",
                snapshotAccessor.isPresent(), Matchers.is(true));
        assertThat("the returned snapshot accessor must not be null",
                snapshotAccessor.get(), Matchers.notNullValue());
    }
}
