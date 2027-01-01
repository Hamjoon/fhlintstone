// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getExtensions() {
//         return this.structureDefinition.getExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR4_getExtensions_8_SBTest {

    @Test
    public void testGetExtensions() {
        final Extension firstExtension = new Extension("http://example.org/StructureDefinition/first");
        final Extension secondExtension = new Extension("http://example.org/StructureDefinition/second");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(firstExtension);
        structureDefinition.addExtension(secondExtension);

        final IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstExtension, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondExtension, IExtensionAccessor.class)).thenReturn(secondAccessor);

        // the constructor expects the cache first and the underlying resource second
        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        final ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // every extension of the underlying resource is mapped to its accessor, in order
        assertNotNull(extensions);
        assertEquals(2, extensions.size());
        assertSame(firstAccessor, extensions.get(0));
        assertSame(secondAccessor, extensions.get(1));
        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));

        // the cache is asked exactly once per extension
        Mockito.verify(cache).getAccessor(firstExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondExtension, IExtensionAccessor.class);

        // a structure definition without extensions results in an empty (never null) list
        final StructureDefinition withoutExtensions = new StructureDefinition();
        final StructureDefinitionAccessorR4 emptyAccessor =
                new StructureDefinitionAccessorR4(cache, withoutExtensions);

        final ImmutableList<IExtensionAccessor> emptyExtensions = emptyAccessor.getExtensions();
        assertNotNull(emptyExtensions);
        assertTrue(emptyExtensions.isEmpty());
        assertThat(emptyExtensions, Matchers.empty());
    }
}
