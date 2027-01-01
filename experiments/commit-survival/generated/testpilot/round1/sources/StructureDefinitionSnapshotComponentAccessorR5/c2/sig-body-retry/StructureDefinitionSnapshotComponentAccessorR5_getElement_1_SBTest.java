// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Collections;

import com.google.common.collect.ImmutableList;

// The snapshot of a StructureDefinition is modelled as a BackboneElement,
// its elements are ElementDefinitions - there are no nested
// "StructureDefinitionComponent"/"ElementComponent" types in org.hl7.fhir.r5.model.StructureDefinition.
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionSnapshotComponentAccessorR5_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // given
        BackboneElement snapshotComponent = Mockito.mock(BackboneElement.class);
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
        ElementDefinition element = new ElementDefinition();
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
