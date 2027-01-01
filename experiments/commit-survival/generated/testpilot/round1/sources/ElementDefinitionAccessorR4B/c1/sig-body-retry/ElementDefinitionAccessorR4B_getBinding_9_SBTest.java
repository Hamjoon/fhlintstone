// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getBinding_9_SBTest {

    @Test
    public void testGetBinding() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped element definition carries no binding ---
        ElementDefinition elementDefinition = new ElementDefinition();
        assertFalse("precondition: no binding set", elementDefinition.hasBinding());

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(cache, elementDefinition);

        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

        assertNotNull("getBinding() must never return null", binding);
        assertFalse("getBinding() must be empty when the element has no binding", binding.isPresent());

        // --- case 2: the wrapped element definition carries a binding ---
        // the concrete binding component type is resolved reflectively so that the
        // test does not depend on its (possibly nested / renamed) simple name
        Class<?> bindingComponentClass = ElementDefinition.class.getMethod("getBinding").getReturnType();
        Object bindingComponent = newBindingComponent(bindingComponentClass);

        Method setter = ElementDefinition.class.getMethod("setBinding", bindingComponentClass);
        setter.invoke(elementDefinition, bindingComponent);
        assertTrue("precondition: binding set", elementDefinition.hasBinding());

        IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(expected);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertNotNull("getBinding() must never return null", result);
        assertTrue("getBinding() must be present when the element has a binding", result.isPresent());
        assertSame("the cached accessor of the binding component must be returned",
                expected, result.get());
        assertThat(result, Matchers.is(Optional.of(expected)));
        Mockito.verify(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
    }

    private static Object newBindingComponent(Class<?> type) throws Exception {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            return Mockito.mock(type);
        }
    }
}
