// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() {
        final String modifierUrl = "http://hl7.org/fhir/StructureDefinition/structuredefinition-standards-status";

        // a structure definition carrying exactly one modifier extension
        final Extension modifierExtension = new Extension(modifierUrl);
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.getModifierExtension().add(modifierExtension);

        // the cache hands out a (mocked) accessor for the modifier extension component
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final IExtensionAccessor expectedAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(modifierExtension), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(expectedAccessor);

        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, cache);

        final ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        // every modifier extension component is resolved through the cache into an accessor
        assertThat(modifierExtensions, Matchers.hasSize(1));
        assertSame(expectedAccessor, modifierExtensions.get(0));
        Mockito.verify(cache)
                .getAccessor(Mockito.same(modifierExtension), Mockito.eq(IExtensionAccessor.class));

        // a structure definition without modifier extensions results in an empty list
        final StructureDefinition withoutModifiers = new StructureDefinition();
        final StructureDefinitionAccessorR4 emptyAccessor =
                new StructureDefinitionAccessorR4(withoutModifiers, cache);

        assertThat(emptyAccessor.getModifierExtensions(), Matchers.hasSize(0));
    }
}
