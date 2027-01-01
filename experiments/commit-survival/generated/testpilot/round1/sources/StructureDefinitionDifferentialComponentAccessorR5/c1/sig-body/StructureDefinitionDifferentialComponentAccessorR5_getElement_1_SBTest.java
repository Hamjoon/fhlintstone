package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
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
        // given a differential component without any <element> and a mocked accessor cache
        StructureDefinition.DifferentialComponent differentialComponent = new StructureDefinition.DifferentialComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(Mockito.mock(IElementDefinitionAccessor.class));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(differentialComponent, cache);

        // when there is no element -> an empty (immutable) list is returned
        assertFalse(differentialComponent.hasElement());
        assertThat(accessor.getElement(), Matchers.hasSize(0));

        // when the differential component contains elements -> one accessor per element
        differentialComponent.addElement();
        differentialComponent.addElement();

        assertTrue(differentialComponent.hasElement());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, Matchers.hasSize(2));
        assertThat(elements.get(0), Matchers.notNullValue());
        assertThat(elements.get(1), Matchers.notNullValue());
    }
}
