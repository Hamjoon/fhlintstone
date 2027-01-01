package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.StructureDefinition;
import java.util.Collections;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4B_getElement_1_STest {

    @Test
    public void testGetElement() {
        StructureDefinition.ElementDefinition elementDefinition = new StructureDefinition.ElementDefinition();
        elementDefinition.setId("name");
        elementDefinition.setPath("Patient.name");

        StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.setElement(Collections.singletonList(elementDefinition));

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(differential);

        assertThat(accessor.getElement(), Matchers.hasSize(1));
        assertNotNull(accessor.getElement().get(0));
    }
}
