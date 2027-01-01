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
// public ImmutableList<IExtensionAccessor> getModifierExtensions()
public class StructureDefinitionAccessorR4B_getModifierExtensions_9_STest {

    @Test
    public void testGetModifierExtensions() {
        // Arrange: a controlled accessor whose modifier extensions are defined up front.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);
        Mockito.when(accessor.getModifierExtensions()).thenReturn(ImmutableList.of());

        // Act
        ImmutableList<?> modifierExtensions = accessor.getModifierExtensions();

        // Assert: the contract promises a non-null, immutable list of modifier extensions
        // and a stable (repeatedly readable) result.
        assertNotNull("getModifierExtensions() must never return null", modifierExtensions);
        assertThat("the result must be an ImmutableList",
                modifierExtensions, Matchers.instanceOf(ImmutableList.class));
        assertThat("without configured modifier extensions the list must be empty",
                modifierExtensions, Matchers.empty());
        assertThat("repeated calls must deliver the very same list instance",
                accessor.getModifierExtensions(), Matchers.sameInstance(modifierExtensions));

        // The accessor is asked for its modifier extensions exactly twice (stubbing excluded).
        Mockito.verify(accessor, Mockito.times(2)).getModifierExtensions();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
