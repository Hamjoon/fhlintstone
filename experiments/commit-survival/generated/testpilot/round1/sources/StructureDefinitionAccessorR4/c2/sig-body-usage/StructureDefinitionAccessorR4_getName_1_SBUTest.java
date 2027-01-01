package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // Case 1: the wrapped StructureDefinition carries a name -> Optional.of(name)
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("FHLintstonePatient");

        StructureDefinitionAccessorR4 namedAccessor = new StructureDefinitionAccessorR4(namedStructureDefinition);

        Optional<String> namedResult = namedAccessor.getName();
        assertThat(namedResult, Matchers.notNullValue());
        assertThat(namedResult.isPresent(), Matchers.is(true));
        assertThat(namedResult.get(), Matchers.equalTo("FHLintstonePatient"));
        assertThat(namedResult, Matchers.equalTo(Optional.of("FHLintstonePatient")));

        // Case 2: the wrapped StructureDefinition has no name -> Optional.empty()
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR4 unnamedAccessor = new StructureDefinitionAccessorR4(unnamedStructureDefinition);

        Optional<String> unnamedResult = unnamedAccessor.getName();
        assertThat(unnamedResult, Matchers.notNullValue());
        assertThat(unnamedResult.isPresent(), Matchers.is(false));
        assertThat(unnamedResult, Matchers.equalTo(Optional.empty()));
        assertFalse(unnamedResult.isPresent());
    }
}
