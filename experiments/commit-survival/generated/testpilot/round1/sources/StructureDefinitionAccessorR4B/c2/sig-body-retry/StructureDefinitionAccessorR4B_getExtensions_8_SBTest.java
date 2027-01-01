// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getExtensions() {
//         return this.structureDefinition.getExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR4B_getExtensions_8_SBTest {

    @Test
    public void testGetExtensions() {
        // given
        Extension firstExtension = new Extension("http://example.org/fhir/StructureDefinition/first", new StringType("first"));
        Extension secondExtension = new Extension("http://example.org/fhir/StructureDefinition/second", new StringType("second"));

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(firstExtension);
        structureDefinition.addExtension(secondExtension);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstExtension, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondExtension, IExtensionAccessor.class)).thenReturn(secondAccessor);

        // the constructor expects the cache first and the resource second
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);

        // when
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // then
        assertNotNull("getExtensions() must never return null", extensions);
        assertThat(extensions, Matchers.hasSize(2));
        assertThat(extensions.get(0), Matchers.sameInstance(firstAccessor));
        assertThat(extensions.get(1), Matchers.sameInstance(secondAccessor));
        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondExtension, IExtensionAccessor.class);

        // a structure definition without extensions results in an empty - but not null - list
        StructureDefinition emptyDefinition = new StructureDefinition();
        StructureDefinitionAccessorR4B emptyAccessor = new StructureDefinitionAccessorR4B(cache, emptyDefinition);

        ImmutableList<IExtensionAccessor> emptyExtensions = emptyAccessor.getExtensions();
        assertNotNull(emptyExtensions);
        assertThat(emptyExtensions, Matchers.empty());
        Mockito.verifyNoMoreInteractions(cache);
    }
}
