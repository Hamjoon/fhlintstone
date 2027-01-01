package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        StructureDefinition.StructureDefinitionDifferentialComponent differentialComponent = new StructureDefinition.StructureDefinitionDifferentialComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR4 accessor = new StructureDefinitionDifferentialComponentAccessorR4(
                differentialComponent, cache);

        // 1) The differential component does not contain any element -> an empty list is returned
        //    and the accessor cache is never queried.
        assertThat(differentialComponent.hasElement(), Matchers.is(false));
        assertThat(accessor.getElement(), Matchers.<IElementDefinitionAccessor>empty());

        // 2) The differential component contains elements -> one accessor per element,
        //    delivered by the cache and kept in the original order.
        ElementDefinition firstElement = new ElementDefinition();
        ElementDefinition secondElement = new ElementDefinition();
        differentialComponent.addElement(firstElement);
        differentialComponent.addElement(secondElement);

        IElementDefinitionAccessor firstElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(
                cache.getAccessor(Mockito.same(firstElement), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstElementAccessor);
        Mockito.when(
                cache.getAccessor(Mockito.same(secondElement), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(secondElementAccessor);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, Matchers.hasSize(2));
        assertThat(elements, Matchers.contains(firstElementAccessor, secondElementAccessor));

        Mockito.verify(cache).getAccessor(Mockito.same(firstElement),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(secondElement),
                Mockito.eq(IElementDefinitionAccessor.class));
    }
}
