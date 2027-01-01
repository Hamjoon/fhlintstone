// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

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
        // given a snapshot component that carries element definitions
        StructureDefinition.SnapshotComponent snapshotComponent = new StructureDefinition.SnapshotComponent();

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("ElementDefinition-0");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("ElementDefinition-1");

        snapshotComponent.addElement(firstElement);
        snapshotComponent.addElement(secondElement);

        assertTrue("the snapshot component should report that it has elements",
                snapshotComponent.hasElement());

        // the cache hands out the accessors for the single element definitions
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(snapshotComponent, cache);

        // when
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // then every element definition of the snapshot is mapped through the cache
        assertNotNull("getElement() must never return null", result);
        assertEquals("both element definitions must be represented", 2, result.size());
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
    }
}
