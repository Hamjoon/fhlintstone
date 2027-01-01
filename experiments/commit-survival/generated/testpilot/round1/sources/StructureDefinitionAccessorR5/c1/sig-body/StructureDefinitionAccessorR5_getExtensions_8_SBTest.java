// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public ImmutableList<IExtensionAccessor> getExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getExtensions() {
//         return this.structureDefinition.getExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class StructureDefinitionAccessorR5_getExtensions_8_SBTest {

    @Test
    public void testGetExtensions() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinition structureDefinition = new StructureDefinition();

        Extension firstExtension = new Extension();
        firstExtension.setUrl("http://example.org/fhir/StructureDefinition/first-extension");
        Extension secondExtension = new Extension();
        secondExtension.setUrl("http://example.org/fhir/StructureDefinition/second-extension");

        structureDefinition.addExtension(firstExtension);
        structureDefinition.addExtension(secondExtension);

        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        Mockito.when(cache.getAccessor(firstExtension, IExtensionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondExtension, IExtensionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        // when
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // then: every extension of the underlying resource is mapped to an accessor,
        //       in the original order and without losing any entry
        assertNotNull("getExtensions() must never return null", extensions);
        assertEquals(2, extensions.size());
        assertSame(firstAccessor, extensions.get(0));
        assertSame(secondAccessor, extensions.get(1));
        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondExtension, IExtensionAccessor.class);

        // and: a resource without extensions results in an empty (but non-null) list
        StructureDefinition withoutExtensions = new StructureDefinition();
        StructureDefinitionAccessorR5 emptyAccessor =
                new StructureDefinitionAccessorR5(cache, withoutExtensions);

        ImmutableList<IExtensionAccessor> emptyResult = emptyAccessor.getExtensions();
        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.empty());
    }
}
