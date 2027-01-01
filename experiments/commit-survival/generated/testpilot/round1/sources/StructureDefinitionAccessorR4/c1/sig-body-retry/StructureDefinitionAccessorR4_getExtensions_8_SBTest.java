// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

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
        // given a structure definition that carries two extensions
        Extension firstExtension = new Extension("http://example.org/fhir/StructureDefinition/first");
        Extension secondExtension = new Extension("http://example.org/fhir/StructureDefinition/second");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(firstExtension);
        structureDefinition.addExtension(secondExtension);

        // the cache hands out a dedicated accessor for every extension component
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IExtensionAccessor.class)))
                .thenReturn(firstAccessor, secondAccessor);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        // when
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // then every extension is mapped to its accessor, in document order
        assertThat(extensions, notNullValue());
        assertThat(extensions, hasSize(2));
        assertThat(extensions, contains(firstAccessor, secondAccessor));

        // and the cache was asked for exactly the extensions of the structure definition
        Mockito.verify(cache).getAccessor(firstExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondExtension, IExtensionAccessor.class);

        // a structure definition without extensions results in an empty list
        StructureDefinitionAccessorR4 emptyAccessor =
                new StructureDefinitionAccessorR4(cache, new StructureDefinition());
        assertThat(emptyAccessor.getExtensions(), notNullValue());
        assertThat(emptyAccessor.getExtensions(), hasSize(0));
    }
}
