// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinitionDifferential;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionDifferentialComponentAccessorR4B_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // --- given ---------------------------------------------------------
        StructureDefinitionDifferential.Component differentialComponent =
                new StructureDefinitionDifferential.Component();

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("StructureDefinition.patient-diff.element-1");

        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("StructureDefinition.patient-diff.element-2");

        differentialComponent.addElement(firstElement);
        differentialComponent.addElement(secondElement);

        assertTrue("precondition: the differential component must contain elements",
                differentialComponent.hasElement());

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IElementDefinitionAccessor firstAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same(firstElement),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(secondElement),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(secondAccessor);

        StructureDefinitionDifferentialComponentAccessorR4B sut =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differentialComponent);

        // --- when ----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> elements = sut.getElement();

        // --- then ----------------------------------------------------------
        assertNotNull("getElement() must never return null", elements);
        assertThat(elements, Matchers.hasSize(2));
        assertThat(elements, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, elements.get(0));
        assertSame(secondAccessor, elements.get(1));

        // a differential component without elements yields an empty list
        StructureDefinitionDifferential.Component emptyComponent =
                new StructureDefinitionDifferential.Component();
        assertFalse("precondition: the differential component must be empty",
                emptyComponent.hasElement());

        StructureDefinitionDifferentialComponentAccessorR4B emptySut =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, emptyComponent);

        ImmutableList<IElementDefinitionAccessor> emptyElements = emptySut.getElement();
        assertNotNull(emptyElements);
        assertThat(emptyElements, Matchers.empty());
        Mockito.verifyNoMoreInteractions(cache);
    }
}
