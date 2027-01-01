// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
// @Override
//     public ImmutableList<IElementDefinitionAccessor> getElement() {
//         if (this.differentialComponent.hasElement()) {
//             return this.differentialComponent.getElement().stream()
//                     .map(element -> getCache().getAccessor(element, IElementDefinitionAccessor.class))
//                     .collect(ImmutableList.toImmutableList());
//         } else {
//             return ImmutableList.of();
//         }
//     }
public class StructureDefinitionDifferentialComponentAccessorR5_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // --- differential component that does contain element definitions ---
        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setPath("StructureDefinition.identifier");
        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setPath("StructureDefinition.identifier.system");

        org.hl7.fhir.r5.model.StructureDefinition.Differential differentialComponent =
                new org.hl7.fhir.r5.model.StructureDefinition.Differential();
        differentialComponent.addElement(firstElement);
        differentialComponent.addElement(secondElement);

        assertTrue(differentialComponent.hasElement());

        IElementDefinitionAccessor firstElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstElement, IElementDefinitionAccessor.class))
                .thenReturn(firstElementAccessor);
        Mockito.when(cache.getAccessor(secondElement, IElementDefinitionAccessor.class))
                .thenReturn(secondElementAccessor);

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(differentialComponent, cache);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertThat(elements, Matchers.contains(firstElementAccessor, secondElementAccessor));
        assertThat(elements, Matchers.hasSize(2));

        Mockito.verify(cache).getAccessor(firstElement, IElementDefinitionAccessor.class);
        Mockito.verify(cache).getAccessor(secondElement, IElementDefinitionAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);

        // --- differential component without any element definition ---
        org.hl7.fhir.r5.model.StructureDefinition.Differential emptyDifferentialComponent =
                new org.hl7.fhir.r5.model.StructureDefinition.Differential();
        assertFalse(emptyDifferentialComponent.hasElement());

        IAccessorCache unusedCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR5 emptyAccessor =
                new StructureDefinitionDifferentialComponentAccessorR5(emptyDifferentialComponent, unusedCache);

        ImmutableList<IElementDefinitionAccessor> emptyElements = emptyAccessor.getElement();

        assertNotNull(emptyElements);
        assertThat(emptyElements, Matchers.empty());
        assertEquals(0, emptyElements.size());

        Mockito.verifyNoMoreInteractions(unusedCache);
    }
}
