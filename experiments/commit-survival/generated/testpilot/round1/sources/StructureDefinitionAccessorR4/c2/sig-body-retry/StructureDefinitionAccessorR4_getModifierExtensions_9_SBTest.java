// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getModifierExtensions() {
//         return this.structureDefinition.getModifierExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR4_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() {
        // given
        final StructureDefinition structureDefinition = new StructureDefinition();
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the constructor takes the cache first and the resource second
        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        // when / then: no modifier extensions at all -> empty (but never null) result
        final ImmutableList<IExtensionAccessor> emptyResult = accessor.getModifierExtensions();
        assertNotNull("getModifierExtensions() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.empty());

        // given: two modifier extensions on the structure definition
        final Extension first = new Extension("http://example.org/StructureDefinition/modifier-one");
        final Extension second = new Extension("http://example.org/StructureDefinition/modifier-two");
        structureDefinition.addModifierExtension(first);
        structureDefinition.addModifierExtension(second);

        final IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        Mockito.when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);

        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();

        // then: every modifier extension is mapped to its accessor, keeping the original order
        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(first, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(second, IExtensionAccessor.class);
    }
}
