// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Collections;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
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
        StructureDefinition.StructureDefinitionComponent snapshotComponent =
                Mockito.mock(StructureDefinition.StructureDefinitionComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(snapshotComponent, cache);

        // when / then: the snapshot component carries no elements -> empty (but never null) list
        Mockito.when(snapshotComponent.hasElement()).thenReturn(false);

        ImmutableList<IElementDefinitionAccessor> resultWithoutElements = accessor.getElement();
        assertNotNull("getElement() must never return null", resultWithoutElements);
        assertTrue("Expected an empty list when the component has no elements",
                resultWithoutElements.isEmpty());

        // when / then: the snapshot component carries elements -> one accessor per element
        StructureDefinition.ElementComponent element = new StructureDefinition.ElementComponent();
        IElementDefinitionAccessor elementAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(snapshotComponent.hasElement()).thenReturn(true);
        Mockito.when(snapshotComponent.getElement())
                .thenReturn(Collections.singletonList(element));
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class))
                .thenReturn(elementAccessor);

        ImmutableList<IElementDefinitionAccessor> resultWithElements = accessor.getElement();

        assertNotNull("getElement() must never return null", resultWithElements);
        assertEquals("Exactly one accessor is expected for one element", 1, resultWithElements.size());
        assertThat(resultWithElements, Matchers.contains(elementAccessor));
        assertSame("The cached accessor of the element must be returned",
                elementAccessor, resultWithElements.get(0));

        Mockito.verify(cache).getAccessor(element, IElementDefinitionAccessor.class);
    }
}
