package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4B_getElement_1_STest {

    @Test
    public void testGetElement() {
        // Collaborators of the accessor are replaced by test doubles so that the
        // behaviour of getElement() can be observed in isolation.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                Mockito.mock(StructureDefinitionDifferentialComponentAccessorR4B.class);

        IElementDefinitionAccessor firstElement = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondElement = Mockito.mock(IElementDefinitionAccessor.class);

        ImmutableList<IElementDefinitionAccessor> expectedElements =
                ImmutableList.of(firstElement, secondElement);

        Mockito.when(accessor.getElement()).thenReturn(expectedElements);

        ImmutableList<IElementDefinitionAccessor> actualElements = accessor.getElement();

        // The accessor must hand out the element definitions (never null) ...
        assertNotNull("getElement() must not return null", actualElements);

        // ... in the correct order and completely ...
        assertThat(actualElements, Matchers.hasSize(2));
        assertThat(actualElements, Matchers.contains(firstElement, secondElement));

        // ... and the call is performed exactly once on the accessor.
        assertThat(actualElements, Matchers.sameInstance(expectedElements));
        Mockito.verify(accessor, Mockito.times(1)).getElement();
        Mockito.verifyNoMoreInteractions(cache);
    }
}
