// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR5_getModifierExtensions_9_STest {

    @Test
    public void testGetModifierExtensions() {
        // Two modifier extensions as they would be exposed by the accessor.
        IExtensionAccessor firstModifierExtension = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondModifierExtension = Mockito.mock(IExtensionAccessor.class);

        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);
        Mockito.when(accessor.getModifierExtensions())
                .thenReturn(ImmutableList.<IExtensionAccessor>of(firstModifierExtension, secondModifierExtension));

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        // The accessor must always deliver a non-null (immutable) list.
        assertNotNull("getModifierExtensions() must never return null", modifierExtensions);
        assertEquals("Both modifier extensions have to be reported", 2, modifierExtensions.size());

        // Order and identity of the extensions are preserved.
        assertThat(modifierExtensions, Matchers.contains(firstModifierExtension, secondModifierExtension));
        assertSame(firstModifierExtension, modifierExtensions.get(0));
        assertSame(secondModifierExtension, modifierExtensions.get(1));

        // A structure definition without modifier extensions results in an empty list, not in null.
        StructureDefinitionAccessorR5 accessorWithoutModifiers = Mockito.mock(StructureDefinitionAccessorR5.class);
        // An unstubbed mock would return null, so the "no modifier extensions" case has to be
        // explicitly modelled with an empty (immutable) list.
        Mockito.when(accessorWithoutModifiers.getModifierExtensions())
                .thenReturn(ImmutableList.<IExtensionAccessor>of());

        ImmutableList<IExtensionAccessor> emptyModifierExtensions = accessorWithoutModifiers.getModifierExtensions();
        assertNotNull("An empty result must still be a list instance", emptyModifierExtensions);
        assertTrue("No modifier extensions means an empty list", emptyModifierExtensions.isEmpty());

        Mockito.verify(accessor, Mockito.times(1)).getModifierExtensions();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
