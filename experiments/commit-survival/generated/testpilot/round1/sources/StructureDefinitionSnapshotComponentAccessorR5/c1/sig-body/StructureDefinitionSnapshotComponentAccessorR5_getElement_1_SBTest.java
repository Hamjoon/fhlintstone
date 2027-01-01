// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Arrays;

import org.hl7.fhir.r5.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
// @Override
//     public ImmutableList<IElementDefinitionAccessor> getElement() {
//         if (this.snapshotComponent.hasElement()) {
//             return this.snapshotComponent.getElement().stream()
//                     .map(element -> getCache().getAccessor(element, IElementDefinitionAccessor.class))
//                     .collect(ImmutableList.toImmutableList());
//         } else {
//             return ImmutableList.of();
//         }
//     }
public class StructureDefinitionSnapshotComponentAccessorR5_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // given
        StructureDefinition.SnapshotComponent snapshotComponent = new StructureDefinition.SnapshotComponent();

        StructureDefinition.ElementComponent firstElement = new StructureDefinition.ElementComponent();
        firstElement.setPath("ElementDefinition.path.first");
        StructureDefinition.ElementComponent secondElement = new StructureDefinition.ElementComponent();
        secondElement.setPath("ElementDefinition.path.second");

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(snapshotComponent, cache);

        // when / then - no elements present -> empty immutable list
        assertFalse(snapshotComponent.hasElement());
        ImmutableList<IElementDefinitionAccessor> emptyResult = accessor.getElement();
        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.<IElementDefinitionAccessor>empty());
        assertEquals(0, emptyResult.size());
        Mockito.verifyNoInteractions(cache);

        // when - elements are added to the snapshot component
        snapshotComponent.setElement(Arrays.asList(firstElement, secondElement));

        // then - every element is mapped through the cache to its accessor
        assertTrue(snapshotComponent.hasElement());
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        assertThat(result, Matchers.containsInAnyOrder(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
