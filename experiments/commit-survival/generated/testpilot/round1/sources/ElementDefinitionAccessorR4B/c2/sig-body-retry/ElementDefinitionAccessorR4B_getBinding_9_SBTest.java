package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getBinding_9_SBTest {

    @Test
    public void testGetBinding() {
        // ------------------------------------------------------------------
        // case 1: the element definition does have a binding component
        // ------------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();

        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setBinding(binding);
        assertTrue("precondition: the element definition must have a binding",
                elementDefinition.hasBinding());

        IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(bindingAccessor);

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, cache);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertNotNull("getBinding() must never return null", result);
        assertTrue("getBinding() must return an Optional for an existing binding",
                result.isPresent());
        assertSame("the cached binding accessor must be returned",
                bindingAccessor, result.get());
        assertThat(result, Matchers.is(Optional.of(bindingAccessor)));

        Mockito.verify(cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);

        // ------------------------------------------------------------------
        // case 2: the element definition has no binding component at all
        // ------------------------------------------------------------------
        ElementDefinition emptyElementDefinition = new ElementDefinition();
        assertFalse("precondition: the element definition must not have a binding",
                emptyElementDefinition.hasBinding());

        ElementDefinitionAccessorR4B emptyAccessor =
                new ElementDefinitionAccessorR4B(emptyElementDefinition, cache);

        Optional<IElementDefinitionBindingComponentAccessor> emptyResult =
                emptyAccessor.getBinding();

        assertNotNull("getBinding() must never return null", emptyResult);
        assertFalse("getBinding() must be empty without a binding component",
                emptyResult.isPresent());
        assertEquals(Optional.empty(), emptyResult);

        Mockito.verifyNoMoreInteractions(cache);
    }
}
