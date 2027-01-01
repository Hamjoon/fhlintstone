// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getModifierExtensions() {
//         return this.structureDefinition.getModifierExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR4B_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() {
        Extension firstModifier = new Extension()
                .setUrl("http://example.org/StructureDefinition/modifier-one");
        Extension secondModifier = new Extension()
                .setUrl("http://example.org/StructureDefinition/modifier-two");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Patient-example-modifiers");
        structureDefinition.addModifierExtension(firstModifier);
        structureDefinition.addModifierExtension(secondModifier);

        // Every lookup performed through the cache yields a dedicated extension accessor.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, invocation -> {
            if ("getAccessor".equals(invocation.getMethod().getName())) {
                return Mockito.mock(IExtensionAccessor.class);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(structureDefinition, cache);

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull("The result must never be null", modifierExtensions);
        assertThat("All modifier extensions have to be mapped",
                modifierExtensions, Matchers.hasSize(2));
        assertThat("No mapped element may be null",
                modifierExtensions, Matchers.everyItem(Matchers.notNullValue()));
        assertNotSame("Each component is mapped to its own accessor",
                modifierExtensions.get(0), modifierExtensions.get(1));

        // A structure definition without modifier extensions results in an empty list.
        StructureDefinition withoutModifiers = new StructureDefinition();
        StructureDefinitionAccessorR4B emptyAccessor =
                new StructureDefinitionAccessorR4B(withoutModifiers, cache);

        ImmutableList<IExtensionAccessor> emptyResult = emptyAccessor.getModifierExtensions();

        assertNotNull("The result must never be null", emptyResult);
        assertThat("Without modifier extensions the list stays empty",
                emptyResult, Matchers.empty());
    }
}
