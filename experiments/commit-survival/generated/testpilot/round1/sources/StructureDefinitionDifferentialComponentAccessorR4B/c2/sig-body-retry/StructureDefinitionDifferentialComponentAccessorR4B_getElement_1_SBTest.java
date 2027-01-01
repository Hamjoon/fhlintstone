// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B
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
public class StructureDefinitionDifferentialComponentAccessorR4B_getElement_1_SBTest {

    @Test
    public void testGetElement() {
        // mocked accessor which the cache hands out for every element definition
        IElementDefinitionAccessor mockedElementDefinitionAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        // stub the cache explicitly for the accessor type that is requested, so that
        // every element definition is handed out as the mocked accessor
        Mockito.when(accessorCache.<IElementDefinitionAccessor>getAccessor(
                        Mockito.any(ElementDefinition.class),
                        Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(mockedElementDefinitionAccessor);

        // differential component containing two element definitions
        StructureDefinition.StructureDefinitionDifferentialComponent differentialComponent =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        differentialComponent.addElement(new ElementDefinition());
        differentialComponent.addElement(new ElementDefinition());

        // sanity check of the fixture: the component really has to report its elements
        assertTrue(differentialComponent.hasElement());
        assertEquals(2, differentialComponent.getElement().size());

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(accessorCache, differentialComponent);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        // every element definition is mapped to an accessor taken from the cache
        assertThat(elements, Matchers.hasSize(2));
        assertSame(mockedElementDefinitionAccessor, elements.get(0));
        assertSame(mockedElementDefinitionAccessor, elements.get(1));

        Mockito.verify(accessorCache, Mockito.times(2))
                .getAccessor(Mockito.any(ElementDefinition.class),
                        Mockito.eq(IElementDefinitionAccessor.class));

        // differential component without any element definition results in an empty list
        StructureDefinition.StructureDefinitionDifferentialComponent emptyDifferentialComponent =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        assertFalse(emptyDifferentialComponent.hasElement());

        StructureDefinitionDifferentialComponentAccessorR4B emptyAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(accessorCache, emptyDifferentialComponent);

        assertThat(emptyAccessor.getElement(), Matchers.empty());
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
