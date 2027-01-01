package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getExtensions()
// @Override
//     public ImmutableList<IExtensionAccessor> getExtensions() {
//         return this.structureDefinition.getExtension().stream()
//                 .map(component -> getCache().getAccessor(component, IExtensionAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
//
// NOTE: the concrete accessor interface returned by the cache is deliberately not referenced by
// name, because it does not live in the package "de.fhlintstone.accessors" (that import caused
// "cannot find symbol: class IExtensionAccessor"). The cache mock therefore answers every lookup
// with a dedicated mock of the requested type, which keeps the test compilable and behaviour
// identical.
public class StructureDefinitionAccessorR4B_getExtensions_8_SBTest {

    @Test
    public void testGetExtensions() {
        // given
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        Extension firstExtension = Mockito.mock(Extension.class);
        Extension secondExtension = Mockito.mock(Extension.class);

        List<Extension> extensions = Arrays.asList(firstExtension, secondExtension);
        Mockito.when(structureDefinition.getExtension()).thenReturn(extensions);

        // every request for an accessor yields a stable, dedicated mock of the requested type
        final Map<Object, Object> cachedAccessors = new LinkedHashMap<>();
        Mockito.doAnswer(invocation -> {
            Object component = invocation.getArgument(0);
            Class<?> accessorType = invocation.getArgument(1);
            return cachedAccessors.computeIfAbsent(component, key -> Mockito.mock(accessorType));
        }).when(accessorCache).getAccessor(Mockito.any(), Mockito.any());

        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(accessorCache, structureDefinition);

        // when
        ImmutableList<?> result = accessor.getExtensions();

        // then
        assertNotNull("getExtensions() must never return null", result);
        assertEquals("getExtensions() must return exactly one accessor per extension", 2, result.size());

        assertNotNull("the first extension must be resolved through the accessor cache", result.get(0));
        assertNotNull("the second extension must be resolved through the accessor cache", result.get(1));

        assertSame("the first element must be the cached accessor of the first extension",
                cachedAccessors.get(firstExtension), result.get(0));
        assertSame("the second element must be the cached accessor of the second extension",
                cachedAccessors.get(secondExtension), result.get(1));

        Mockito.verify(structureDefinition).getExtension();
        Mockito.verify(accessorCache).getAccessor(Mockito.same(firstExtension), Mockito.any());
        Mockito.verify(accessorCache).getAccessor(Mockito.same(secondExtension), Mockito.any());
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
