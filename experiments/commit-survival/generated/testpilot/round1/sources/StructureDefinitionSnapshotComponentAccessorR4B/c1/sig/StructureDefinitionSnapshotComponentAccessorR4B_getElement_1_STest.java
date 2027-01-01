// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR4B_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor only needs the cache for (re-)using already created accessors,
        // therefore a plain mock is sufficient for this unit test.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build the wrapped snapshot component with two element definitions.
        StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setId("StructureDefinition");
        component.addElement(new ElementDefinition().setId("StructureDefinition.url"));
        component.addElement(new ElementDefinition().setId("StructureDefinition.version"));

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        // The accessor must always deliver a (possibly empty) list ...
        assertThat("getElement() must not return null", elements, Matchers.notNullValue());
        // ... and it must expose one accessor for every element definition of the component.
        assertThat("one accessor per element definition", elements, Matchers.hasSize(2));
        assertThat("the list must mirror the wrapped component",
                elements, Matchers.hasSize(component.getElement().size()));
    }
}
