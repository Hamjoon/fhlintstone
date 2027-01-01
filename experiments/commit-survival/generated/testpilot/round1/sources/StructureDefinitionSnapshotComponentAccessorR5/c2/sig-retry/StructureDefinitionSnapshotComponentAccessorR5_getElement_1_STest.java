// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR5_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor is built on top of the shared accessor cache, which is
        // replaced by a mock so that no real FHIR resources are required here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The constructor also needs the snapshot component the accessors are
        // derived from - a plain (empty) instance is sufficient here.
        StructureDefinition.StructureDefinitionSnapshotComponent component =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, component);

        // getElement() must always deliver a (possibly empty) list of element
        // definition accessors for the snapshot component - never null.
        assertThat(accessor.getElement(), Matchers.notNullValue());
    }
}
