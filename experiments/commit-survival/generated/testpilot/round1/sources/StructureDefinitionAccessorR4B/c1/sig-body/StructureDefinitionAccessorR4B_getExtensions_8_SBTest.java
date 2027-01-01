package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IExtensionAccessor;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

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
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        Extension firstExtension = Mockito.mock(Extension.class);
        Extension secondExtension = Mockito.mock(Extension.class);

        IExtensionAccessor firstExtensionAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondExtensionAccessor = Mockito.mock(IExtensionAccessor.class);

        List<Extension> extensions = Arrays.asList(firstExtension, secondExtension);
        Mockito.when(structureDefinition.getExtension()).thenReturn(extensions);

        Mockito.when(accessorCache.getAccessor(firstExtension, IExtensionAccessor.class))
                .thenReturn(firstExtensionAccessor);
        Mockito.when(accessorCache.getAccessor(secondExtension, IExtensionAccessor.class))
                .thenReturn(secondExtensionAccessor);

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(accessorCache, structureDefinition);

        // when
        ImmutableList<IExtensionAccessor> result = accessor.getExtensions();

        // then
        assertNotNull("getExtensions() must never return null", result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstExtensionAccessor, secondExtensionAccessor));

        Mockito.verify(structureDefinition).getExtension();
        Mockito.verify(accessorCache).getAccessor(firstExtension, IExtensionAccessor.class);
        Mockito.verify(accessorCache).getAccessor(secondExtension, IExtensionAccessor.class);
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
