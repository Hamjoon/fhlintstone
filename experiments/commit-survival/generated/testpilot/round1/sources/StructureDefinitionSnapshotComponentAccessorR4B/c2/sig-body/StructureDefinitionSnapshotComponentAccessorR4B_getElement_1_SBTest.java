// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B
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
public class StructureDefinitionSnapshotComponentAccessorR4B_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // given a snapshot component that carries two element definitions
        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("StructureDefinition.snapshot.element[0]");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("StructureDefinition.snapshot.element[1]");

        StructureDefinition.SnapshotComponent snapshotComponent = new StructureDefinition.SnapshotComponent();
        snapshotComponent.setElement(new ArrayList<>(Arrays.asList(firstElement, secondElement)));

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionSnapshotComponentAccessorR4B underTest =
                new StructureDefinitionSnapshotComponentAccessorR4B(snapshotComponent, cache);

        // when
        ImmutableList<IElementDefinitionAccessor> result = underTest.getElement();

        // then every element definition is resolved through the accessor cache, in original order
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // and a snapshot component without any element yields an empty, non-null list
        StructureDefinition.SnapshotComponent emptyComponent = new StructureDefinition.SnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR4B emptyUnderTest =
                new StructureDefinitionSnapshotComponentAccessorR4B(emptyComponent, cache);

        ImmutableList<IElementDefinitionAccessor> emptyResult = emptyUnderTest.getElement();

        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertThat(emptyResult, Matchers.<IElementDefinitionAccessor>empty());
    }
}
