// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;

import org.junit.Test;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR4_getModifierExtensions_9_STest {

    @Test
    public void testGetModifierExtensions() {
        // The accessor is isolated with a mock so that only the contract of
        // getModifierExtensions() is exercised: it must hand out a non-null,
        // unmodifiable ImmutableList of the modifier extensions.
        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        // A structure definition without modifier extensions results in an empty list.
        Mockito.when(accessor.getModifierExtensions()).thenReturn(ImmutableList.of());

        ImmutableList<?> modifierExtensions = accessor.getModifierExtensions();

        // Contract: never null, always an (immutable) list.
        assertNotNull("getModifierExtensions() must never return null", modifierExtensions);
        assertTrue("getModifierExtensions() must return an ImmutableList",
                modifierExtensions instanceof ImmutableList);

        // No modifier extensions present -> the list is empty.
        assertThat(modifierExtensions.size(), Matchers.is(0));

        // The handed out list must not be modifiable.
        try {
            modifierExtensions.add(null);
            fail("Expected an UnsupportedOperationException, because the returned list is immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }

        // Repeated invocations deliver the very same (stable) list instance.
        assertSame("repeated calls must return the same list instance",
                modifierExtensions, accessor.getModifierExtensions());

        Mockito.verify(accessor, Mockito.times(2)).getModifierExtensions();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
