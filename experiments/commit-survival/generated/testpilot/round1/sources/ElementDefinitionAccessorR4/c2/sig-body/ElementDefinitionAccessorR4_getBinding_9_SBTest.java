// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
// @Override
//     public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
//         if (this.elementDefinition.hasBinding()) {
//             return Optional.of(getCache()
//                     .getAccessor(
//                             this.elementDefinition.getBinding(), IElementDefinitionBindingComponentAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getBinding_9_SBTest {

    @Test
    public void testGetBinding() {
        // given an element definition that carries no binding at all
        ElementDefinition elementDefinition = new ElementDefinition();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(elementDefinition, cache);

        assertFalse(elementDefinition.hasBinding());

        // when the binding is requested
        Optional<IElementDefinitionBindingComponentAccessor> resultWithoutBinding = accessor.getBinding();

        // then an empty optional is returned and the cache is never queried
        assertThat(resultWithoutBinding.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), resultWithoutBinding);
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.any());

        // and given the element definition now carries a binding component
        ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        elementDefinition.setBinding(binding);
        assertTrue(elementDefinition.hasBinding());

        IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(expected);

        // when the binding is requested again
        Optional<IElementDefinitionBindingComponentAccessor> resultWithBinding = accessor.getBinding();

        // then the accessor delivered by the cache is wrapped into a present optional
        assertThat(resultWithBinding.isPresent(), Matchers.is(true));
        assertSame(expected, resultWithBinding.get());
        Mockito.verify(cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    }
}
