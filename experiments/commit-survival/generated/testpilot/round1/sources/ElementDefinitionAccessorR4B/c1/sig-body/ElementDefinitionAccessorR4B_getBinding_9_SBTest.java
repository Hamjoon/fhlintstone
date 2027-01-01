// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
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
public class ElementDefinitionAccessorR4B_getBinding_9_SBTest {

    @Test
    public void testGetBinding() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped element definition carries no binding ---
        ElementDefinition elementDefinition = new ElementDefinition();
        assertFalse("precondition: no binding set", elementDefinition.hasBinding());

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, cache);

        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

        assertNotNull("getBinding() must never return null", binding);
        assertFalse("getBinding() must be empty when the element has no binding", binding.isPresent());
        // the cache must not be touched at all in this case
        Mockito.verifyNoMoreInteractions(cache);

        // --- case 2: the wrapped element definition carries a binding ---
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        elementDefinition.setBinding(bindingComponent);
        assertTrue("precondition: binding set", elementDefinition.hasBinding());

        IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(bindingComponent, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(expected);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertNotNull("getBinding() must never return null", result);
        assertTrue("getBinding() must be present when the element has a binding", result.isPresent());
        assertSame("the cached accessor of the binding component must be returned",
                expected, result.get());
        assertThat(result, Matchers.is(Optional.of(expected)));
        Mockito.verify(cache)
                .getAccessor(bindingComponent, IElementDefinitionBindingComponentAccessor.class);
    }
}
