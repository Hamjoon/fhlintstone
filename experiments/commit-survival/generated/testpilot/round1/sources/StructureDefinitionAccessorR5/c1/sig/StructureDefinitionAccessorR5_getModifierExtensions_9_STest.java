// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR5_getModifierExtensions_9_STest {

    @Test
    public void testGetModifierExtensions() {
        // --- case 1: a structure definition without any modifier extensions ---
        StructureDefinition emptyDefinition = new StructureDefinition();
        emptyDefinition.setId("empty-definition");
        emptyDefinition.setName("EmptyDefinition");

        StructureDefinitionAccessorR5 emptyAccessor = new StructureDefinitionAccessorR5(emptyDefinition);

        assertNotNull("getModifierExtensions() must never return null", emptyAccessor.getModifierExtensions());
        assertThat(emptyAccessor.getModifierExtensions(), Matchers.empty());

        // --- case 2: a structure definition with modifier extensions ---
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("test-definition");
        structureDefinition.setUrl("http://example.org/StructureDefinition/test-definition");
        structureDefinition.setName("TestDefinition");

        Extension firstModifier = new Extension();
        firstModifier.setUrl("http://example.org/StructureDefinition/test-definition#first");

        Extension secondModifier = new Extension();
        secondModifier.setUrl("http://example.org/StructureDefinition/test-definition#second");

        structureDefinition.addModifierExtension(firstModifier);
        structureDefinition.addModifierExtension(secondModifier);

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(structureDefinition);

        // every modifier extension of the wrapped resource is exposed exactly once
        assertThat(accessor.getModifierExtensions(), Matchers.hasSize(2));
        assertThat(accessor.getModifierExtensions(), Matchers.not(Matchers.empty()));
        assertThat(accessor.getModifierExtensions(), Matchers.everyItem(Matchers.notNullValue()));

        // the result is derived from the wrapped structure definition
        assertEquals(2, structureDefinition.getModifierExtension().size());
    }
}
