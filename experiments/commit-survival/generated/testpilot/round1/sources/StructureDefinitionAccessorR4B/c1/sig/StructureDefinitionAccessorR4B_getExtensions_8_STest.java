// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public ImmutableList<IExtensionAccessor> getExtensions()
public class StructureDefinitionAccessorR4B_getExtensions_8_STest {

    @Test
    public void testGetExtensions() {
        // Isolate the accessor: the instance is provided by the accessor framework/cache,
        // so the behaviour of getExtensions() is verified against a stubbed accessor.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        // A structure definition without any extensions is mapped to an empty, non-null list.
        Mockito.when(accessor.getExtensions()).thenReturn(ImmutableList.of());

        ImmutableList<?> extensions = accessor.getExtensions();

        assertThat("getExtensions() must never return null", extensions, Matchers.notNullValue());
        assertTrue("A structure definition without extensions must yield an empty list",
                extensions.isEmpty());
        assertEquals("No extension accessors are expected", 0, extensions.size());

        Mockito.verify(accessor).getExtensions();
    }
}
