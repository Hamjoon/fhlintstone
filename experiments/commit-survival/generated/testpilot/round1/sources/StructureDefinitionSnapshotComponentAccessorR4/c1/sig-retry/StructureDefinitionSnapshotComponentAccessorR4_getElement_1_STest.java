// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor needs a cache to hand out / memoise the child accessors.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build a realistic snapshot component of a StructureDefinition ...
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-snapshot-component");
        structureDefinition.setName("TestSnapshotComponent");
        structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/test-snapshot-component");
        structureDefinition.setType("Patient");

        // The snapshot of a StructureDefinition is modelled by the nested
        // backbone element type StructureDefinition.Snapshot (there is no
        // nested type called "SnapshotComponent" in the HAPI FHIR R4 model).
        StructureDefinition.Snapshot snapshotComponent = new StructureDefinition.Snapshot();
        snapshotComponent.setId("test-snapshot-component");

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("test-snapshot-component:first");
        firstElement.setPath("test-snapshot-component.first");
        snapshotComponent.addElement(firstElement);

        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("test-snapshot-component:second");
        secondElement.setPath("test-snapshot-component.second");
        snapshotComponent.addElement(secondElement);

        structureDefinition.setSnapshot(snapshotComponent);

        // ... and wrap it in the accessor under test.
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshotComponent);

        // getElement() must deliver one accessor per element definition of the snapshot component.
        List<?> elements = accessor.getElement();

        assertNotNull("getElement() must never return null", elements);
        assertThat(elements, Matchers.hasSize(2));
        assertThat(elements, Matchers.everyItem(Matchers.notNullValue()));

        // Calling it again must stay stable (no state corruption / no duplicates).
        assertThat(accessor.getElement(), Matchers.hasSize(2));
        assertThat(accessor.getElement(), Matchers.sameInstance(accessor.getElement()));
    }
}
