// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR5_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor cache is only used to hand out child accessors, so a plain
        // mock is sufficient for exercising getElement().
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build a differential component that carries two element definitions.
        StructureDefinition.StructureDefinitionDifferentialComponent component =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        component.addElement(new ElementDefinition("ele-1"));
        component.addElement(new ElementDefinition("ele-2"));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component);

        // getElement() must never return null ...
        assertThat(accessor.getElement(), Matchers.notNullValue());

        // ... and it must expose every element definition of the wrapped component.
        assertEquals(2, accessor.getElement().size());
    }
}
