// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import de.fhlintstone.accessors.model.IExtensionAccessor;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getModifierExtensions() {
//         return this.structureDefinition.getModifierExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR5_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() {
        // given: a structure definition carrying two modifier extensions
        Extension firstModifierExtension = new Extension();
        Extension secondModifierExtension = new Extension();

        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        Mockito.when(structureDefinition.getModifierExtension())
                .thenReturn(Arrays.asList(firstModifierExtension, secondModifierExtension));

        // the cache hands out an accessor for every modifier extension component
        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstModifierExtension, IExtensionAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondModifierExtension, IExtensionAccessor.class))
                .thenReturn(secondAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(structureDefinition, cache);

        // when
        List<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        // then: every modifier extension is mapped through the cache, preserving order
        assertNotNull("The result must never be null", modifierExtensions);
        assertThat(modifierExtensions, Matchers.hasSize(2));
        assertThat(modifierExtensions, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstModifierExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondModifierExtension, IExtensionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and: a structure definition without modifier extensions yields an empty result
        StructureDefinition emptyStructureDefinition = Mockito.mock(StructureDefinition.class);
        Mockito.when(emptyStructureDefinition.getModifierExtension())
                .thenReturn(Collections.emptyList());

        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionAccessorR5 emptyAccessor =
                new StructureDefinitionAccessorR5(emptyStructureDefinition, emptyCache);

        List<IExtensionAccessor> emptyModifierExtensions = emptyAccessor.getModifierExtensions();

        assertNotNull("The result must never be null", emptyModifierExtensions);
        assertThat(emptyModifierExtensions, Matchers.empty());
        Mockito.verifyZeroInteractions(emptyCache);
    }
}
