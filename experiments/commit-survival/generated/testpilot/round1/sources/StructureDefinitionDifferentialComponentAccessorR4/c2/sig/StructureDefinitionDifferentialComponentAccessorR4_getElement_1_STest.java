package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() {
        // given: a differential component holding two element definitions
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        differential.getElement().add(new ElementDefinition("Patient.name"));
        differential.getElement().add(new ElementDefinition("Patient.gender"));

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when: the accessor is created and its elements are requested
        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(differential, accessorCache);

        // then: every element of the differential is exposed as an accessor
        assertThat(accessor.getElement(), Matchers.notNullValue());
        assertThat(accessor.getElement(), Matchers.hasSize(2));
    }
}
