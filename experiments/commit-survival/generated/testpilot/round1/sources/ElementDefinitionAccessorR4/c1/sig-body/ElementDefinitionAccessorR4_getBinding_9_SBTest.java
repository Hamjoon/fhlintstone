// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        // given
        ElementDefinition elementDefinition = mock(ElementDefinition.class);
        IAccessorCache cache = mock(IAccessorCache.class);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(elementDefinition, cache);

        // case 1: the element definition carries no binding -> Optional.empty() and the cache is untouched
        when(elementDefinition.hasBinding()).thenReturn(false);

        Optional<IElementDefinitionBindingComponentAccessor> missingBinding = accessor.getBinding();

        assertThat(missingBinding.isPresent(), is(Matchers.equalTo(false)));
        assertFalse(missingBinding.isPresent());
        assertEquals(Optional.empty(), missingBinding);
        verify(cache, never()).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));

        // case 2: the element definition carries a binding -> the accessor is delivered by the cache
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        IElementDefinitionBindingComponentAccessor expectedAccessor =
                mock(IElementDefinitionBindingComponentAccessor.class);

        when(elementDefinition.hasBinding()).thenReturn(true);
        when(elementDefinition.getBinding()).thenReturn(bindingComponent);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

        assertTrue(binding.isPresent());
        assertSame(expectedAccessor, binding.get());
        verify(cache).getAccessor(eq(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
    }
}
